package com.parking.model;

import java.time.LocalDateTime;

/**
 * Bike - A subclass of Vehicle representing a motorcycle/bike.
 * 
 * Extends the Vehicle class and adds a hasSidecar field.
 */
public class Bike extends Vehicle {
    
    // Additional field specific to Bike
    private final boolean hasSidecar;
    
    /**
     * Constructor for Bike.
     * 
     * @param licensePlate The bike's license plate number
     * @param entryTime    The time when the bike entered the parking lot
     * @param hasSidecar   Whether the bike has a sidecar
     */
    public Bike(String licensePlate, LocalDateTime entryTime, boolean hasSidecar) {
        super(licensePlate, entryTime);
        this.hasSidecar = hasSidecar;
    }
    
    /**
     * Overridden method returning "Bike".
     * 
     * @return The vehicle type as "Bike"
     */
    @Override
    public String getVehicleType() {
        return "Bike";
    }
    
    /**
     * Checks if the bike has a sidecar.
     * 
     * @return true if the bike has a sidecar, false otherwise
     */
    public boolean hasSidecar() {
        return hasSidecar;
    }
}