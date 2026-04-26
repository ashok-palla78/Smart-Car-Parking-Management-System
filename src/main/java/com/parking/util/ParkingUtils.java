package com.parking.util;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.function.Supplier;

/**
 * ParkingUtils - Utility class with static helper methods.
 * 
 * Provides formatting and generation utilities for the parking system.
 */
public class ParkingUtils {
    
    // Private constructor to prevent instantiation
    private ParkingUtils() {}
    
    // Formatter for date/time output
    private static final DateTimeFormatter DATE_TIME_FORMATTER = 
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    
    // Random instance for plate generation
    private static final Random random = new Random();
    
    /**
     * Formats a Duration into a human-readable string.
     * 
     * @param d The duration to format
     * @return A string like "X hours Y minutes"
     */
    public static String formatDuration(Duration d) {
        long hours = d.toHours();
        long minutes = d.toMinutes() % 60;
        
        if (hours > 0 && minutes > 0) {
            return hours + " hour(s) " + minutes + " minute(s)";
        } else if (hours > 0) {
            return hours + " hour(s)";
        } else {
            return minutes + " minute(s)";
        }
    }
    
    /**
     * Formats a LocalDateTime into a readable string.
     * 
     * @param dt The date/time to format
     * @return A formatted string like "dd-MM-yyyy HH:mm"
     */
    public static String formatDateTime(LocalDateTime dt) {
        if (dt == null) {
            return "N/A";
        }
        return dt.format(DATE_TIME_FORMATTER);
    }
    
    /**
     * Generates a random license plate.
     * Format: 3 uppercase letters + 3 digits (e.g., "ABC123")
     * 
     * @return A Supplier that generates random license plates
     */
    public static Supplier<String> generatePlate() {
        return () -> {
            // Generate 3 random uppercase letters
            StringBuilder letters = new StringBuilder();
            for (int i = 0; i < 3; i++) {
                letters.append((char) ('A' + random.nextInt(26)));
            }
            
            // Generate 3 random digits
            StringBuilder digits = new StringBuilder();
            for (int i = 0; i < 3; i++) {
                digits.append(random.nextInt(10));
            }
            
            return letters.toString() + digits.toString();
        };
    }
    
    /**
     * Generates a single random license plate.
     * 
     * @return A random license plate string
     */
    public static String generateRandomPlate() {
        return generatePlate().get();
    }
    
    /**
     * Validates a license plate format.
     * Accepts alphanumeric strings of 2-10 characters.
     * 
     * @param licensePlate The license plate to validate
     * @return true if valid
     */
    public static boolean isValidLicensePlate(String licensePlate) {
        if (licensePlate == null || licensePlate.trim().isEmpty()) {
            return false;
        }
        return licensePlate.length() >= 2 && licensePlate.length() <= 10;
    }
    
    /**
     * Prints a separator line for console output.
     * 
     * @param length The length of the separator
     */
    public static void printSeparator(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append("-");
        }
        System.out.println(sb.toString());
    }
    
    /**
     * Prints a centered title.
     * 
     * @param title The title to print
     * @param width The total width
     */
    public static void printTitle(String title, int width) {
        int padding = (width - title.length()) / 2;
        String centered = " ".repeat(Math.max(0, padding)) + title;
        System.out.println(centered);
    }
}