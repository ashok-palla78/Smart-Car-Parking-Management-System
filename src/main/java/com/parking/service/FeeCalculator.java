package com.parking.service;

import com.parking.model.Vehicle;
import java.time.Duration;

/**
 * FeeCalculator - Service class for calculating parking fees.
 * 
 * Uses if-else statements (compatible with Java 8) to determine fees based on vehicle type.
 * Implements different hourly rates for different vehicle types.
 */
public class FeeCalculator {
    
    // Base hourly rates for each vehicle type
    private static final double CAR_RATE = 2.50;
    private static final double BIKE_RATE = 1.00;
    private static final double TRUCK_RATE = 4.00;
    
    /**
     * Calculates the parking fee based on vehicle type and duration.
     * Uses if-else to determine the rate.
     * 
     * @param vehicle  The vehicle for which to calculate the fee
     * @param duration The parking duration
     * @return The calculated fee rounded to 2 decimal places
     * @throws IllegalArgumentException if vehicle type is unknown
     */
    public static double calculate(Vehicle vehicle, Duration duration) {
        // Get the base rate using if-else (Java 8 compatible)
        double baseRate;
        String vehicleType = vehicle.getVehicleType();
        
        if (vehicleType.equals("Car")) {
            baseRate = CAR_RATE;
        } else if (vehicleType.equals("Bike")) {
            baseRate = BIKE_RATE;
        } else if (vehicleType.equals("Truck")) {
            baseRate = TRUCK_RATE;
        } else {
            throw new IllegalArgumentException("Unknown vehicle type: " + vehicleType);
        }
        
        // Calculate hours (duration in minutes / 60.0)
        double minutes = duration.toMinutes();
        double hours = minutes / 60.0;
        
        // Minimum charge is 1 hour
        double minimumHours = Math.max(1.0, hours);
        
        // Calculate and return the fee rounded to 2 decimal places
        double fee = minimumHours * baseRate;
        return Math.round(fee * 100.0) / 100.0;
    }
    
    /**
     * Overloaded method that calculates fee from a ParkingRecord.
     * 
     * @param record The parking record
     * @return The calculated fee
     */
    public static double calculate(com.parking.model.ParkingRecord record) {
        return calculate(record.getVehicle(), record.getParkingDuration());
    }
    
    /**
     * Gets the base rate for a vehicle type.
     * 
     * @param vehicleType The type of vehicle
     * @return The base hourly rate
     */
    public static double getBaseRate(String vehicleType) {
        if (vehicleType.equals("Car")) {
            return CAR_RATE;
        } else if (vehicleType.equals("Bike")) {
            return BIKE_RATE;
        } else if (vehicleType.equals("Truck")) {
            return TRUCK_RATE;
        } else {
            throw new IllegalArgumentException("Unknown vehicle type: " + vehicleType);
        }
    }
}