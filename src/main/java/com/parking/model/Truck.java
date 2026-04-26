package com.parking.model;

import java.time.LocalDateTime;

/**
 * Truck - A subclass of Vehicle representing a truck.
 * 
 * Extends the Vehicle class and adds a cargoCapacityTons field.
 */
public class Truck extends Vehicle {
    
    // Additional field specific to Truck
    private final double cargoCapacityTons;
    
    /**
     * Constructor for Truck.
     * 
     * @param licensePlate     The truck's license plate number
     * @param entryTime        The time when the truck entered the parking lot
     * @param cargoCapacityTons The cargo capacity in tons
     */
    public Truck(String licensePlate, LocalDateTime entryTime, double cargoCapacityTons) {
        super(licensePlate, entryTime);
        this.cargoCapacityTons = cargoCapacityTons;
    }
    
    /**
     * Overridden method returning "Truck".
     * 
     * @return The vehicle type as "Truck"
     */
    @Override
    public String getVehicleType() {
        return "Truck";
    }
    
    /**
     * Gets the cargo capacity in tons.
     * 
     * @return The cargo capacity in tons
     */
    public double getCargoCapacityTons() {
        return cargoCapacityTons;
    }
}