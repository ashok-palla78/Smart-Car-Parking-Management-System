package com.parking.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * ParkingRecord - A class representing a parking transaction.
 * 
 * This is a regular immutable class (compatible with Java 8).
 * Includes validation in the constructor and helper methods.
 */
public class ParkingRecord {
    
    // Fields - all final for immutability
    private final String recordId;
    private final Vehicle vehicle;
    private final LocalDateTime entryTime;
    private final LocalDateTime exitTime;
    
    /**
     * Constructor with validation.
     * 
     * @param recordId  The unique identifier for this parking record (must not be null or blank)
     * @param vehicle   The vehicle being parked (must not be null)
     * @param entryTime The time when the vehicle entered (must not be null)
     * @throws IllegalArgumentException if validation fails
     */
    public ParkingRecord(String recordId, Vehicle vehicle, LocalDateTime entryTime) {
        this(recordId, vehicle, entryTime, null);
    }
    
    /**
     * Full constructor with all fields.
     * 
     * @param recordId  The unique identifier for this parking record
     * @param vehicle   The vehicle being parked
     * @param entryTime The entry time
     * @param exitTime  The exit time (can be null for active parking)
     */
    public ParkingRecord(String recordId, Vehicle vehicle, LocalDateTime entryTime, LocalDateTime exitTime) {
        // Validate recordId
        if (recordId == null || recordId.isEmpty()) {
            throw new IllegalArgumentException("Record ID cannot be null or blank");
        }
        // Validate vehicle
        Objects.requireNonNull(vehicle, "Vehicle cannot be null");
        // Validate entryTime
        Objects.requireNonNull(entryTime, "Entry time cannot be null");
        
        this.recordId = recordId;
        this.vehicle = vehicle;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
    }
    
    /**
     * Creates a new ParkingRecord with a generated UUID.
     * 
     * @param vehicle   The vehicle being parked
     * @param entryTime The entry time
     * @return A new ParkingRecord with a generated recordId
     */
    public static ParkingRecord create(Vehicle vehicle, LocalDateTime entryTime) {
        return new ParkingRecord(UUID.randomUUID().toString(), vehicle, entryTime, null);
    }
    
    // Getters
    public String getRecordId() {
        return recordId;
    }
    
    public Vehicle getVehicle() {
        return vehicle;
    }
    
    public LocalDateTime getEntryTime() {
        return entryTime;
    }
    
    public LocalDateTime getExitTime() {
        return exitTime;
    }
    
    /**
     * Calculates the parking duration.
     * If exitTime is null, uses the current time as the exit time.
     * 
     * @return The duration between entry and exit times
     */
    public Duration getParkingDuration() {
        LocalDateTime effectiveExitTime = (exitTime != null) ? exitTime : LocalDateTime.now();
        return Duration.between(entryTime, effectiveExitTime);
    }
    
    /**
     * Checks if this parking record is still active (vehicle has not exited).
     * 
     * @return true if exitTime is null (vehicle still parked), false otherwise
     */
    public boolean isActive() {
        return exitTime == null;
    }
    
    /**
     * Gets the license plate from the vehicle.
     * 
     * @return The license plate string
     */
    public String getLicensePlate() {
        return vehicle.getLicensePlate();
    }
    
    /**
     * Gets the vehicle type from the vehicle.
     * 
     * @return The vehicle type string
     */
    public String getVehicleType() {
        return vehicle.getVehicleType();
    }
    
    /**
     * Creates a new ParkingRecord with an updated exit time.
     * Since the class is immutable, we create a new instance.
     * 
     * @param exitTime The new exit time
     * @return A new ParkingRecord with the exit time set
     */
    public ParkingRecord withExitTime(LocalDateTime exitTime) {
        return new ParkingRecord(this.recordId, this.vehicle, this.entryTime, exitTime);
    }
    
    @Override
    public String toString() {
        if (isActive()) {
            return String.format("ParkingRecord[id=%s, vehicle=%s, entry=%s, status=ACTIVE]",
                recordId, vehicle.getVehicleType(), entryTime);
        } else {
            return String.format("ParkingRecord[id=%s, vehicle=%s, entry=%s, exit=%s, duration=%s]",
                recordId, vehicle.getVehicleType(), entryTime, exitTime, getParkingDuration());
        }
    }
}