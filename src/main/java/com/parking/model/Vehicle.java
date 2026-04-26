package com.parking.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Vehicle - Abstract base class for all vehicle types.
 * 
 * This is a regular abstract class (compatible with Java 8).
 * Uses instanceof for type checking (modern but compatible).
 */
public abstract class Vehicle {
    
    // Fields for license plate and entry time
    protected String licensePlate;
    protected LocalDateTime entryTime;
    
    // DateTimeFormatter for consistent date/time formatting
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    
    /**
     * Constructor that initializes both license plate and entry time.
     * 
     * @param licensePlate The vehicle's license plate number
     * @param entryTime    The time when the vehicle entered the parking lot
     */
    public Vehicle(String licensePlate, LocalDateTime entryTime) {
        this.licensePlate = licensePlate;
        this.entryTime = entryTime;
    }
    
    /**
     * Abstract method that must be implemented by all vehicle types.
     * Returns the type of vehicle as a String.
     * 
     * @return The vehicle type (Car, Bike, or Truck)
     */
    public abstract String getVehicleType();
    
    /**
     * Gets the license plate of the vehicle.
     * 
     * @return The license plate string
     */
    public String getLicensePlate() {
        return licensePlate;
    }
    
    /**
     * Gets the entry time of the vehicle.
     * 
     * @return The entry time as LocalDateTime
     */
    public LocalDateTime getEntryTime() {
        return entryTime;
    }
    
    /**
     * Describes the vehicle using instanceof pattern matching.
     * Returns a formatted description based on the specific vehicle type.
     * 
     * @return A formatted string describing the vehicle
     */
    public String describe() {
        // Using instanceof pattern matching (compatible with Java 8+)
        if (this instanceof Car) {
            Car c = (Car) this;
            return String.format("Car[plate=%s, doors=%d, entered=%s]", 
                licensePlate, c.getNumberOfDoors(), entryTime.format(FORMATTER));
        } else if (this instanceof Bike) {
            Bike b = (Bike) this;
            return String.format("Bike[plate=%s, sidecar=%s, entered=%s]", 
                licensePlate, b.hasSidecar() ? "Yes" : "No", entryTime.format(FORMATTER));
        } else if (this instanceof Truck) {
            Truck t = (Truck) this;
            return String.format("Truck[plate=%s, capacity=%.1f tons, entered=%s]", 
                licensePlate, t.getCargoCapacityTons(), entryTime.format(FORMATTER));
        } else {
            return String.format("Vehicle[plate=%s, type=%s, entered=%s]", 
                licensePlate, getVehicleType(), entryTime.format(FORMATTER));
        }
    }
    
    @Override
    public String toString() {
        return describe();
    }
}