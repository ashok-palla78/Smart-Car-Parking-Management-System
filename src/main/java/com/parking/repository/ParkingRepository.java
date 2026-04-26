package com.parking.repository;

import com.parking.model.ParkingRecord;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * ParkingRepository - Repository class for persisting parking records.
 * 
 * Uses Java NIO2 (java.nio.file) for file operations.
 * Saves records to a text file in a pipe-delimited format.
 */
public class ParkingRepository {
    
    // The file path for storing parking data
    private final Path filePath;
    
    // DateTimeFormatter for parsing/formatting dates
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    
    /**
     * Constructor that sets the default file path.
     */
    public ParkingRepository() {
        this(Paths.get("parking_data.txt"));
    }
    
    /**
     * Constructor with custom file path.
     * 
     * @param filePath The path to the parking data file
     */
    public ParkingRepository(Path filePath) {
        this.filePath = filePath;
    }
    
    /**
     * Saves all parking records to the file.
     * Each record is serialized to a line in the format:
     * recordId|licensePlate|vehicleType|entryTime|exitTime(or ACTIVE)
     * 
     * @param records The list of parking records to save
     */
    public void saveRecords(List<ParkingRecord> records) {
        try {
            List<String> lines = new ArrayList<>();
            
            for (ParkingRecord record : records) {
                lines.add(formatRecord(record));
            }
            
            // Write all lines to file (create new or overwrite existing)
            Files.write(filePath, lines, 
                StandardOpenOption.CREATE, 
                StandardOpenOption.TRUNCATE_EXISTING);
            
            System.out.println("✓ Saved " + records.size() + " records to " + filePath);
            
        } catch (IOException e) {
            System.err.println("Error saving records: " + e.getMessage());
        }
    }
    
    /**
     * Loads raw records from the file.
     * 
     * @return List of strings (one per line), or empty list if file doesn't exist
     */
    public List<String> loadRawRecords() {
        try {
            return Files.readAllLines(filePath);
        } catch (NoSuchFileException e) {
            // File doesn't exist yet - return empty list
            return new ArrayList<>();
        } catch (IOException e) {
            System.err.println("Error loading records: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Appends a single record to the file.
     * 
     * @param record The parking record to append
     */
    public void appendRecord(ParkingRecord record) {
        try {
            String line = formatRecord(record) + "\n";
            // Java 8 compatible way to write string
            byte[] bytes = line.getBytes();
            Files.write(filePath, bytes, 
                StandardOpenOption.APPEND, 
                StandardOpenOption.CREATE);
            
            System.out.println("✓ Appended record: " + record.getRecordId());
            
        } catch (IOException e) {
            System.err.println("Error appending record: " + e.getMessage());
        }
    }
    
    /**
     * Formats a ParkingRecord into a pipe-delimited string.
     * 
     * @param record The record to format
     * @return A formatted string: recordId|licensePlate|vehicleType|entryTime|exitTime
     */
    private String formatRecord(ParkingRecord record) {
        String exitTimeStr = record.getExitTime() != null 
            ? record.getExitTime().format(DATE_FORMAT) 
            : "ACTIVE";
        
        return String.join("|",
            record.getRecordId(),
            record.getVehicle().getLicensePlate(),
            record.getVehicle().getVehicleType(),
            record.getEntryTime().format(DATE_FORMAT),
            exitTimeStr
        );
    }
    
    /**
     * Parses a line from the file into a ParkingRecord.
     * Note: This is a simplified version - in production you'd reconstruct the Vehicle objects.
     * 
     * @param line The line to parse
     * @return A string representation of the parsed data
     */
    public String parseRecord(String line) {
        String[] parts = line.split("\\|");
        if (parts.length >= 5) {
            return String.format("Record[id=%s, plate=%s, type=%s, entry=%s, exit=%s]",
                parts[0], parts[1], parts[2], parts[3], parts[4]);
        }
        return "Invalid record format";
    }
    
    /**
     * Gets the file path being used.
     * 
     * @return The Path object
     */
    public Path getFilePath() {
        return filePath;
    }
    
    /**
     * Checks if the data file exists.
     * 
     * @return true if the file exists
     */
    public boolean dataFileExists() {
        return Files.exists(filePath);
    }
    
    /**
     * Deletes the data file if it exists.
     */
    public void clearDataFile() {
        try {
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                System.out.println("✓ Deleted data file: " + filePath);
            }
        } catch (IOException e) {
            System.err.println("Error deleting file: " + e.getMessage());
        }
    }
}