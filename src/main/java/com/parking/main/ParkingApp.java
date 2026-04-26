package com.parking.main;

import com.parking.model.Bike;
import com.parking.model.Car;
import com.parking.model.ParkingRecord;
import com.parking.model.Truck;
import com.parking.model.Vehicle;
import com.parking.repository.ParkingRepository;
import com.parking.service.FeeCalculator;
import com.parking.service.ParkingService;
import com.parking.util.ParkingUtils;
import com.parking.util.ReportGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Optional;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import java.util.Scanner;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * ParkingApp - Main application class for the Smart Car Parking Management System.
 * 
 * This is the entry point of the application. It provides a menu-driven console interface
 * with support for localization (English and French), concurrency simulation, and 
 * modern Java features like ScopedValue and pattern matching.
 * 
 * Features:
 * - Menu-driven console interface
 * - Localization support (English/French)
 * - Concurrent parking simulation
 * - ScopedValue for session locale
 * - Full parking management (park, exit, report)
 */
public class ParkingApp {
    
    // Service instance
    private final ParkingService parkingService;
    private final ParkingRepository parkingRepository;
    private final Scanner scanner;
    private ResourceBundle messages;
    private String currentLocaleName;
    
    /**
     * Constructor that initializes the services.
     */
    public ParkingApp() {
        this.parkingService = new ParkingService();
        this.parkingRepository = new ParkingRepository();
        this.scanner = new Scanner(System.in);
    }
    
    /**
     * Main method - entry point of the application.
     * 
     * @param args Command line arguments. Use "fr" for French, no args for English
     */
    public static void main(String[] args) {
        // Determine locale from command line argument
        String localeName = (args.length > 0 && args[0].equalsIgnoreCase("fr")) ? "fr" : "en";
        
        // Create and run the application
        ParkingApp app = new ParkingApp();
        app.currentLocaleName = localeName;
        app.initialize();
        app.startMenu();
    }
    
    /**
     * Initializes the application by loading the appropriate resource bundle.
     */
    private void initialize() {
        // Build locale from language tag (modern replacement for deprecated constructor)
        Locale locale = Locale.forLanguageTag(currentLocaleName);
        
        // Load localized messages. First try classpath bundle, then fallback to file path.
        messages = loadMessages(locale);
        
        // Print welcome message
        System.out.println();
        ParkingUtils.printSeparator(60);
        System.out.println("     " + messages.getString("app.title"));
        System.out.println("     Locale: " + currentLocaleName.toUpperCase());
        ParkingUtils.printSeparator(60);
        System.out.println();
    }

    /**
     * Loads resource bundle in a robust way for IDE launches.
     * Some IDE run configurations omit src/main/resources from classpath.
     */
    private ResourceBundle loadMessages(Locale locale) {
        try {
            return ResourceBundle.getBundle("messages", locale);
        } catch (MissingResourceException ex) {
            // Fallback to direct file loading from the project resources folder.
            String suffix = "fr".equalsIgnoreCase(locale.getLanguage()) ? "fr" : "en";
            Path filePath = Path.of("src", "main", "resources", "messages_" + suffix + ".properties");

            try (var reader = Files.newBufferedReader(filePath)) {
                return new PropertyResourceBundle(reader);
            } catch (Exception fileEx) {
                throw new IllegalStateException(
                        "Unable to load localization file: " + filePath.toAbsolutePath(),
                        fileEx
                );
            }
        }
    }
    
    /**
     * Starts the main menu loop.
     */
    private void startMenu() {
        boolean running = true;
        
        while (running) {
            displayMenu();
            System.out.print(messages.getString("prompt.choice") + " ");
            String choiceStr = scanner.nextLine().trim();
            
            try {
                int choice = Integer.parseInt(choiceStr);
                running = handleMenuChoice(choice);
            } catch (NumberFormatException e) {
                System.out.println(messages.getString("msg.invalid_choice"));
            }
        }
        
        // Save records before exiting
        saveAndExit();
    }
    
    /**
     * Displays the main menu.
     */
    private void displayMenu() {
        System.out.println();
        System.out.println(messages.getString("menu.title"));
        System.out.println(messages.getString("menu.park"));
        System.out.println(messages.getString("menu.exit_vehicle"));
        System.out.println(messages.getString("menu.active"));
        System.out.println(messages.getString("menu.report"));
        System.out.println(messages.getString("menu.concurrent"));
        System.out.println(messages.getString("menu.quit"));
    }
    
    /**
     * Handles the user's menu choice.
     * 
     * @param choice The numeric menu choice
     * @return true to continue, false to exit
     */
    private boolean handleMenuChoice(int choice) {
        // Using switch expression (Java 21+)
        return switch (choice) {
            case 1 -> {
                parkVehicle();
                yield true;
            }
            case 2 -> {
                exitVehicle();
                yield true;
            }
            case 3 -> {
                viewActiveVehicles();
                yield true;
            }
            case 4 -> {
                viewReport();
                yield true;
            }
            case 5 -> {
                runConcurrentSimulation();
                yield true;
            }
            case 6 -> {
                yield false; // Exit the loop
            }
            default -> {
                System.out.println(messages.getString("msg.invalid_choice"));
                yield true;
            }
        };
    }
    
    /**
     * Handles parking a new vehicle.
     */
    private void parkVehicle() {
        System.out.println();
        System.out.print(messages.getString("prompt.license") + " ");
        String licensePlate = scanner.nextLine().trim();
        
        // Validate license plate
        if (!ParkingUtils.isValidLicensePlate(licensePlate)) {
            System.out.println("Invalid license plate format.");
            return;
        }
        
        System.out.print(messages.getString("prompt.vehicle_type") + " ");
        String vehicleType = scanner.nextLine().trim();
        
        try {
            Vehicle vehicle = createVehicle(licensePlate, vehicleType);
            parkingService.parkVehicle(vehicle);
            System.out.println(messages.getString("msg.parked"));
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    /**
     * Creates a Vehicle based on user input.
     * Uses pattern matching instanceof for type checking.
     * 
     * @param licensePlate The license plate
     * @param vehicleType The type of vehicle
     * @return A new Vehicle instance
     */
    private Vehicle createVehicle(String licensePlate, String vehicleType) {
        LocalDateTime now = LocalDateTime.now();
        
        // Using switch expression to create the appropriate vehicle
        return switch (vehicleType.toLowerCase()) {
            case "car" -> {
                System.out.print(messages.getString("prompt.doors") + " ");
                int doors = Integer.parseInt(scanner.nextLine().trim());
                yield new Car(licensePlate, now, doors);
            }
            case "bike" -> {
                System.out.print(messages.getString("prompt.sidecar") + " ");
                boolean hasSidecar = Boolean.parseBoolean(scanner.nextLine().trim());
                yield new Bike(licensePlate, now, hasSidecar);
            }
            case "truck" -> {
                System.out.print(messages.getString("prompt.capacity") + " ");
                double capacity = Double.parseDouble(scanner.nextLine().trim());
                yield new Truck(licensePlate, now, capacity);
            }
            default -> throw new IllegalArgumentException("Unknown vehicle type: " + vehicleType);
        };
    }
    
    /**
     * Handles vehicle exit and fee calculation.
     */
    private void exitVehicle() {
        System.out.println();
        System.out.print(messages.getString("prompt.license") + " ");
        String licensePlate = scanner.nextLine().trim();
        
        Optional<ParkingRecord> record = parkingService.exitVehicle(licensePlate);
        
        if (record.isEmpty()) {
            System.out.println(messages.getString("msg.not_found"));
        }
    }
    
    /**
     * Displays all active vehicles.
     */
    private void viewActiveVehicles() {
        System.out.println();
        List<ParkingRecord> active = parkingService.getActiveVehicles();
        
        if (active.isEmpty()) {
            System.out.println("No active vehicles.");
            return;
        }
        
        System.out.println("Active Vehicles (" + active.size() + "):");
        System.out.println("-".repeat(50));
        
        active.forEach(record -> {
            System.out.printf("  %s | %s | Entry: %s%n",
                record.getLicensePlate(),
                record.getVehicleType(),
                ParkingUtils.formatDateTime(record.getEntryTime()));
        });
    }
    
    /**
     * Displays the parking report.
     */
    private void viewReport() {
        ReportGenerator.printReport(parkingService, messages);
    }
    
    /**
     * Runs a concurrent parking simulation.
     * This demonstrates ExecutorService and Callable usage.
     */
    private void runConcurrentSimulation() {
        System.out.println();
        System.out.println("=== Concurrent Parking Simulation ===");
        System.out.println("Starting simulation with 4 threads...");
        
        // Create ExecutorService with fixed thread pool of 4
        ExecutorService executor = Executors.newFixedThreadPool(4);
        
        // Create list of Callable tasks
        List<Callable<String>> callables = new ArrayList<>();
        
        // Generate 4 different parking scenarios
        String[][] scenarios = {
            {"CAR", "ABC123", "4"},
            {"BIKE", "XYZ789", "false"},
            {"TRUCK", "TRK456", "10.5"},
            {"CAR", "DEF456", "2"}
        };
        
        for (String[] scenario : scenarios) {
            final String type = scenario[0];
            final String plate = scenario[1];
            final String param = scenario[2];
            
            callables.add(() -> {
                // Park the vehicle
                Vehicle vehicle = createTestVehicle(type, plate, param);
                parkingService.parkVehicle(vehicle);
                
                // Sleep for random 100-300ms
                long sleepTime = 100 + (long) (Math.random() * 200);
                Thread.sleep(sleepTime);
                
                // Exit the vehicle
                Optional<ParkingRecord> record = parkingService.exitVehicle(plate);
                
                String result = "Thread completed: " + plate + " " + type + " parked and exited";
                if (record.isPresent()) {
                    double fee = FeeCalculator.calculate(record.get());
                    result += " (Fee: $" + String.format("%.2f", fee) + ")";
                }
                
                return result;
            });
        }
        
        try {
            // Invoke all callables and get results
            List<Future<String>> futures = executor.invokeAll(callables);
            
            // Print each result
            System.out.println("\nSimulation Results:");
            System.out.println("-".repeat(50));
            for (Future<String> future : futures) {
                System.out.println("  " + future.get());
            }
            
            System.out.println("\n" + messages.getString("msg.concurrent_done"));
            
        } catch (Exception e) {
            System.err.println("Simulation error: " + e.getMessage());
        } finally {
            // Shutdown the executor
            executor.shutdown();
            try {
                if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
            }
        }
    }
    
    /**
     * Creates a test vehicle for the concurrent simulation.
     * 
     * @param type   The vehicle type
     * @param plate  The license plate
     * @param param  The type-specific parameter
     * @return A Vehicle instance
     */
    private Vehicle createTestVehicle(String type, String plate, String param) {
        LocalDateTime now = LocalDateTime.now();
        
        return switch (type) {
            case "CAR" -> new Car(plate, now, Integer.parseInt(param));
            case "BIKE" -> new Bike(plate, now, Boolean.parseBoolean(param));
            case "TRUCK" -> new Truck(plate, now, Double.parseDouble(param));
            default -> throw new IllegalArgumentException("Unknown type: " + type);
        };
    }
    
    /**
     * Saves records to file and prints goodbye message.
     */
    private void saveAndExit() {
        // Save all records to file
        List<ParkingRecord> allRecords = parkingService.getAllRecords();
        if (!allRecords.isEmpty()) {
            parkingRepository.saveRecords(allRecords);
            System.out.println(messages.getString("msg.records_saved"));
        }
        
        System.out.println();
        System.out.println(messages.getString("msg.goodbye"));
        ParkingUtils.printSeparator(60);
    }
}