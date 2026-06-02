package com.logiwhale.pipeline.ingestion;

import com.logiwhale.pipeline.model.Port;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PortCsvReader {
    public List<Port> readPorts(Path filePath) throws IOException {
        List<Port> ports = new ArrayList<>();
        
        try (Reader reader = new FileReader(filePath.toFile());
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT
                     .builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .build())) {
            
            for (CSVRecord record : csvParser) {
                try {
                    Port port = parsePort(record);
                    ports.add(port);
                } catch (IllegalArgumentException e) {
                    System.err.println("Skipping invalid port record: " + record + " - " + e.getMessage());
                }
            }
        }
        
        return ports;
    }
    
    private Port parsePort(CSVRecord record) {
        String portId = record.get("port_id");
        String portName = record.get("port_name");
        double latMin = parseDouble(record, "lat_min");
        double latMax = parseDouble(record, "lat_max");
        double lonMin = parseDouble(record, "lon_min");
        double lonMax = parseDouble(record, "lon_max");
        int dailyBerthCost = parseInt(record, "daily_berth_cost");
        
        if (latMin > latMax) {
            throw new IllegalArgumentException("lat_min cannot be greater than lat_max");
        }
        if (lonMin > lonMax) {
            throw new IllegalArgumentException("lon_min cannot be greater than lon_max");
        }
        
        return new Port(portId, portName, latMin, latMax, lonMin, lonMax, dailyBerthCost);
    }
    
    private double parseDouble(CSVRecord record, String fieldName) {
        String value = record.get(fieldName);
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid " + fieldName + ": " + value);
        }
    }
    
    private int parseInt(CSVRecord record, String fieldName) {
        String value = record.get(fieldName);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid " + fieldName + ": " + value);
        }
    }
}
