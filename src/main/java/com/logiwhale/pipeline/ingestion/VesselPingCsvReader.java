package com.logiwhale.pipeline.ingestion;

import com.logiwhale.pipeline.model.VesselPing;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Path;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class VesselPingCsvReader {
    public List<VesselPing> readVesselPings(Path filePath) throws IOException {
        List<VesselPing> pings = new ArrayList<>();
        
        try (Reader reader = new FileReader(filePath.toFile());
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT
                     .builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .build())) {
            
            for (CSVRecord record : csvParser) {
                try {
                    VesselPing ping = parseVesselPing(record);
                    pings.add(ping);
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    System.err.println("Skipping invalid vessel ping record: " + record + " - " + e.getMessage());
                }
            }
        }
        
        return pings;
    }
    
    private VesselPing parseVesselPing(CSVRecord record) {
        String vesselId = record.get("vessel_id");
        Instant timestamp = parseTimestamp(record.get("timestamp"));
        double latitude = parseDouble(record, "latitude");
        double longitude = parseDouble(record, "longitude");
        double currentDraftMeters = parseDouble(record, "current_draft_meters");
        double speedKnots = parseDouble(record, "speed_knots");
        
        return new VesselPing(vesselId, timestamp, latitude, longitude, currentDraftMeters, speedKnots);
    }
    
    private Instant parseTimestamp(String timestampStr) {
        try {
            return Instant.parse(timestampStr);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid timestamp format: " + timestampStr + 
                    ". Expected ISO-8601 format (e.g., 2026-05-01T06:00:00Z)");
        }
    }
    
    private double parseDouble(CSVRecord record, String fieldName) {
        String value = record.get(fieldName);
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid " + fieldName + ": " + value);
        }
    }
}
