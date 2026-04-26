package com.parking.util;

import com.parking.model.ParkingRecord;
import com.parking.service.FeeCalculator;
import com.parking.service.ParkingService;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * ReportGenerator - Generates reports and statistics for the parking system.
 * 
 * Uses Java streams and collectors to analyze parking data.
 */
public class ReportGenerator {
    
    /**
     * Prints a comprehensive report of the parking service.
     * 
     * @param service The ParkingService to generate the report from
     * @param bundle  The ResourceBundle for localized messages
     */
    public static void printReport(ParkingService service, ResourceBundle bundle) {
        System.out.println();
        ParkingUtils.printSeparator(50);
        System.out.println("         " + bundle.getString("app.title"));
        ParkingUtils.printSeparator(50);
        System.out.println();
        
        // Total vehicles processed
        int totalVehicles = service.size();
        System.out.println(bundle.getString("report.total") + " " + totalVehicles);
        
        // Currently active vehicles
        long activeCount = service.countActiveVehicles();
        System.out.println(bundle.getString("report.active") + " " + activeCount);
        
        // Most frequent vehicle type
        String mostFrequent = getMostFrequentVehicleType(service);
        System.out.println(bundle.getString("report.frequent") + " " + mostFrequent);
        
        // Total earnings from completed records
        List<ParkingRecord> allRecords = service.getAllRecords();
        double totalEarnings = allRecords.stream()
            .filter(r -> !r.isActive())
            .mapToDouble(FeeCalculator::calculate)
            .sum();
        System.out.println(bundle.getString("report.earnings") + String.format("%.2f", totalEarnings));
        
        System.out.println();
        ParkingUtils.printSeparator(50);
        
        // List active vehicles if any
        List<ParkingRecord> activeVehicles = service.getActiveVehicles();
        if (!activeVehicles.isEmpty()) {
            System.out.println("\nActive Vehicles:");
            System.out.println("-".repeat(50));
            activeVehicles.forEach(record -> {
                System.out.printf("  %s | %s | Entry: %s%n",
                    record.getLicensePlate(),
                    record.getVehicleType(),
                    ParkingUtils.formatDateTime(record.getEntryTime()));
            });
        }
        
        System.out.println();
    }
    
    /**
     * Gets the most frequent vehicle type from the service.
     * 
     * @param service The ParkingService
     * @return The most frequent vehicle type, or "None" if no vehicles
     */
    private static String getMostFrequentVehicleType(ParkingService service) {
        Map<String, List<ParkingRecord>> byType = service.getVehiclesByType();
        
        if (byType.isEmpty()) {
            return "None";
        }
        
        return byType.entrySet().stream()
            .max((e1, e2) -> Integer.compare(e1.getValue().size(), e2.getValue().size()))
            .map(Map.Entry::getKey)
            .orElse("None");
    }
    
    /**
     * Prints a detailed report for a specific vehicle type.
     * 
     * @param service    The ParkingService
     * @param vehicleType The vehicle type to report on
     */
    public static void printTypeReport(ParkingService service, String vehicleType) {
        Map<String, List<ParkingRecord>> byType = service.getVehiclesByType();
        List<ParkingRecord> records = byType.get(vehicleType);
        
        if (records == null || records.isEmpty()) {
            System.out.println("No " + vehicleType + " records found.");
            return;
        }
        
        System.out.println("\n" + vehicleType + " Report:");
        System.out.println("-".repeat(40));
        System.out.println("Total: " + records.size());
        
        long active = records.stream().filter(ParkingRecord::isActive).count();
        long completed = records.size() - active;
        
        System.out.println("Active: " + active);
        System.out.println("Completed: " + completed);
        
        double totalEarnings = records.stream()
            .filter(r -> !r.isActive())
            .mapToDouble(FeeCalculator::calculate)
            .sum();
        System.out.println("Total Earnings: $" + String.format("%.2f", totalEarnings));
    }
    
    /**
     * Prints a summary of all vehicle types.
     * 
     * @param service The ParkingService
     */
    public static void printTypeSummary(ParkingService service) {
        Map<String, List<ParkingRecord>> byType = service.getVehiclesByType();
        
        System.out.println("\nVehicle Type Summary:");
        System.out.println("-".repeat(40));
        
        byType.forEach((type, records) -> {
            long active = records.stream().filter(ParkingRecord::isActive).count();
            System.out.printf("  %s: %d total (%d active)%n", 
                type, records.size(), active);
        });
    }
}