package com.parking.model;

import java.time.LocalDateTime;

/**
 * Car - A subclass of Vehicle representing a car.
 * 
 * Extends the Vehicle class and adds a numberOfDoors field.
 * Uses constructor with validation.
 */
public class Car extends Vehicle {
    
    // Additional field specific to Car
    private final int numberOfDoors;
    
    /**
     * Constructor for Car with validation.
     * 
     * @param licensePlate The car's license plate number
     * @param entryTime    The time when the car entered the parking lot
     * @param numberOfDoors The number of doors (must be greater than 0)
     * @throws IllegalArgumentException if numberOfDoors is not positive
     */
    public Car(String licensePlate, LocalDateTime entryTime, int numberOfDoors) {
        super(licensePlate, entryTime);
        // Validate number of doors
        if (numberOfDoors <= 0) {
            throw new IllegalArgumentException("Number of doors must be greater than 0");
        }
        this.numberOfDoors = numberOfDoors;
    }
    
    /**
     * Overridden method returning "Car".
     * 
     * @return The vehicle type as "Car"
     */
    @Override
    public String getVehicleType() {
        return "Car";
    }
    
    /**
     * Gets the number of doors.
     * 
     * @return The number of doors
     */
    public int getNumberOfDoors() {
        return numberOfDoors;
    }
}