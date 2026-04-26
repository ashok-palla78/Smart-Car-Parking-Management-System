package com.parking.service;

import com.parking.model.ParkingRecord;
import com.parking.model.Vehicle;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * ParkingService - Core service for managing parking operations.
 * 
 * Uses ConcurrentHashMap for thread-safe in-memory storage of parking records.
 * Implements all parking operations using modern Java streams and collectors.
 */
public class ParkingService {
    
    // Thread-safe in-memory storage using ConcurrentHashMap
    private final ConcurrentHashMap<String, ParkingRecord> parkingStore;
    
    /**
     * Constructor that initializes the ConcurrentHashMap.
     */
    public ParkingService() {
        this.parkingStore = new ConcurrentHashMap<>();
    }
    
    /**
     * Parks a vehicle by creating a new ParkingRecord and storing it.
     * 
     * @param vehicle The vehicle to park
     */
    public void parkVehicle(Vehicle vehicle) {
        // Create a new parking record with UUID
        ParkingRecord record = ParkingRecord.create(vehicle, LocalDateTime.now());
        
        // Store in the map using license plate as key
        parkingStore.put(vehicle.getLicensePlate(), record);
        
        // Print confirmation
        System.out.println("✓ " + vehicle.getVehicleType() + " parked successfully: " + vehicle.getLicensePlate());
    }
    
    /**
     * Exits a vehicle by finding its active record, setting exit time, and calculating fee.
     * 
     * @param licensePlate The license plate of the vehicle to exit
     * @return Optional containing the completed ParkingRecord, or empty if not found
     */
    public Optional<ParkingRecord> exitVehicle(String licensePlate) {
        // Find the active record for this license plate using stream
        final String searchPlate = licensePlate;
        Optional<ParkingRecord> activeRecord = parkingStore.values().stream()
            .filter(r -> r.getLicensePlate().equalsIgnoreCase(searchPlate))
            .filter(r -> r.isActive())
            .findFirst();
        
        return activeRecord.map(record -> {
            // Create a new record with exit time (records are immutable)
            LocalDateTime exitTime = LocalDateTime.now();
            ParkingRecord completedRecord = record.withExitTime(exitTime);
            
            // Calculate the parking fee
            double fee = FeeCalculator.calculate(completedRecord);
            
            // Print the fee
            System.out.println("✓ Vehicle exited: " + licensePlate);
            System.out.println("  Parking fee: $" + String.format("%.2f", fee));
            System.out.println("  Duration: " + formatDuration(completedRecord.getParkingDuration()));
            
            // Remove from the map
            parkingStore.remove(licensePlate);
            
            return completedRecord;
        });
    }
    
    /**
     * Gets all active (currently parked) vehicles.
     * 
     * @return List of active ParkingRecords
     */
    public List<ParkingRecord> getActiveVehicles() {
        return parkingStore.values().stream()
            .filter(r -> r.isActive())
            .collect(Collectors.toList());
    }
    
    /**
     * Gets all vehicles grouped by their type.
     * 
     * @return Map with vehicle type as key and list of ParkingRecords as value
     */
    public Map<String, List<ParkingRecord>> getVehiclesByType() {
        return parkingStore.values().stream()
            .collect(Collectors.groupingBy(r -> r.getVehicleType()));
    }
    
    /**
     * Partitions records into active and completed groups.
     * 
     * @return Map with Boolean key (true = active, false = completed)
     */
    public Map<Boolean, List<ParkingRecord>> getPartitionedByActivity() {
        return parkingStore.values().stream()
            .collect(Collectors.partitioningBy(r -> r.isActive()));
    }
    
    /**
     * Finds the vehicle that has been parked the longest.
     * 
     * @return Optional containing the longest parked record, or empty if none
     */
    public Optional<ParkingRecord> getLongestParkedVehicle() {
        Comparator<ParkingRecord> comparator = Comparator.comparingLong(r -> r.getParkingDuration().toMinutes());
        return parkingStore.values().stream().max(comparator);
    }
    
    /**
     * Counts the number of currently active vehicles.
     * 
     * @return Count of active vehicles
     */
    public long countActiveVehicles() {
        return parkingStore.values().stream()
            .filter(r -> r.isActive())
            .count();
    }
    
    /**
     * Prints all vehicles sorted by entry time.
     */
    public void printAllVehiclesSorted() {
        Comparator<ParkingRecord> comparator = Comparator.comparing(r -> r.getEntryTime());
        parkingStore.values().stream()
            .sorted(comparator)
            .forEach(record -> System.out.println("  " + record));
    }
    
    /**
     * Checks if any trucks are currently parked.
     * 
     * @return true if at least one truck is parked
     */
    public boolean anyTrucksParked() {
        return parkingStore.values().stream()
            .anyMatch(r -> "Truck".equals(r.getVehicleType()));
    }
    
    /**
     * Checks if all vehicles have a valid license plate.
     * 
     * @return true if all vehicles have non-null license plates
     */
    public boolean allVehiclesHaveLicensePlate() {
        return parkingStore.values().stream()
            .allMatch(r -> r.getLicensePlate() != null);
    }
    
    /**
     * Prints a summary of all distinct vehicle types currently in the system.
     */
    public void printVehicleTypesSummary() {
        System.out.println("Vehicle types in system:");
        parkingStore.values().stream()
            .map(r -> r.getVehicleType())
            .distinct()
            .forEach(type -> System.out.println("  - " + type));
    }
    
    /**
     * Gets the first N vehicles sorted by entry time.
     * 
     * @param n Number of vehicles to return
     * @return List of up to N ParkingRecords
     */
    public List<ParkingRecord> getFirstNVehicles(int n) {
        Comparator<ParkingRecord> comparator = Comparator.comparing(r -> r.getEntryTime());
        return parkingStore.values().stream()
            .sorted(comparator)
            .limit(n)
            .collect(Collectors.toList());
    }
    
    /**
     * Calculates total earnings from completed parking records.
     * 
     * @param completedRecords List of completed (exited) parking records
     * @return Total earnings
     */
    public double getTotalEarnings(List<ParkingRecord> completedRecords) {
        return completedRecords.stream()
            .filter(r -> !r.isActive())
            .mapToDouble(r -> FeeCalculator.calculate(r))
            .sum();
    }
    
    /**
     * Gets all records indexed by license plate.
     * 
     * @return Map with license plate as key and ParkingRecord as value
     */
    public Map<String, ParkingRecord> getRecordsByLicensePlate() {
        return parkingStore.values().stream()
            .collect(Collectors.toMap(
                r -> r.getLicensePlate(),
                r -> r
            ));
    }
    
    /**
     * Gets all records (both active and completed).
     * 
     * @return List of all ParkingRecords
     */
    public List<ParkingRecord> getAllRecords() {
        return new ArrayList<>(parkingStore.values());
    }
    
    /**
     * Clears all parking records.
     */
    public void clear() {
        parkingStore.clear();
    }
    
    /**
     * Gets the size of the parking store.
     * 
     * @return Number of records in the store
     */
    public int size() {
        return parkingStore.size();
    }
    
    // =========================================================================
    // Java 8 Compatible Implementation
    // =========================================================================
    
    /**
     * Batches active vehicles into groups of 2.
     * This is a Java 8 compatible implementation.
     * 
     * @return List of lists, each containing up to 2 active parking records
     */
    public List<List<ParkingRecord>> batchActiveVehicles() {
        List<ParkingRecord> active = getActiveVehicles();
        List<List<ParkingRecord>> batches = new ArrayList<>();
        for (int i = 0; i < active.size(); i += 2) {
            int end = Math.min(i + 2, active.size());
            batches.add(active.subList(i, end));
        }
        return batches;
    }
    
    // Helper method to format duration
    private String formatDuration(Duration duration) {
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        if (hours > 0) {
            return hours + " hour(s) " + minutes + " minute(s)";
        }
        return minutes + " minute(s)";
    }
}