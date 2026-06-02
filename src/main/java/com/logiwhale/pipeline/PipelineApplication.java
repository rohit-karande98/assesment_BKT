package com.logiwhale.pipeline;

import com.logiwhale.pipeline.analytics.AnchorToBerthAnalyzer;
import com.logiwhale.pipeline.analytics.DraftAnomalyDetector;
import com.logiwhale.pipeline.ingestion.PortCsvReader;
import com.logiwhale.pipeline.ingestion.VesselPingCsvReader;
import com.logiwhale.pipeline.model.Port;
import com.logiwhale.pipeline.model.PortVisit;
import com.logiwhale.pipeline.model.VesselPing;
import com.logiwhale.pipeline.transformation.PortVisitDetector;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class PipelineApplication {
    private static final String DATASET_DIR = "./dataset";
    private static final String PORT_GEOFENCES_FILE = "port_geofences.csv";
    private static final String VESSEL_PINGS_FILE = "vessel_pings.csv";
    private static final String OUTPUT_DIR = "./output";
    
    public static void main(String[] args) {
        try {
            PipelineApplication app = new PipelineApplication();
            app.run();
            System.out.println("Pipeline execution completed successfully.");
        } catch (Exception e) {
            System.err.println("Pipeline execution failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    public void run() throws IOException {
        Path datasetPath = Paths.get(DATASET_DIR).toAbsolutePath().normalize();
        Path portGeofencesPath = datasetPath.resolve(PORT_GEOFENCES_FILE);
        Path vesselPingsPath = datasetPath.resolve(VESSEL_PINGS_FILE);
        
        System.out.println("Loading data from: " + datasetPath);
        
        if (!Files.exists(portGeofencesPath)) {
            throw new IOException("Port geofences file not found: " + portGeofencesPath);
        }
        if (!Files.exists(vesselPingsPath)) {
            throw new IOException("Vessel pings file not found: " + vesselPingsPath);
        }
        
        PortCsvReader portReader = new PortCsvReader();
        List<Port> ports = portReader.readPorts(portGeofencesPath);
        System.out.println("Loaded " + ports.size() + " ports");
        
        VesselPingCsvReader pingReader = new VesselPingCsvReader();
        List<VesselPing> pings = pingReader.readVesselPings(vesselPingsPath);
        System.out.println("Loaded " + pings.size() + " vessel pings");
        
        PortVisitDetector visitDetector = new PortVisitDetector(ports);
        List<PortVisit> visits = visitDetector.detectPortVisits(pings);
        System.out.println("Detected " + visits.size() + " port visits");
        
        AnchorToBerthAnalyzer delayAnalyzer = new AnchorToBerthAnalyzer();
        List<AnchorToBerthAnalyzer.DelayResult> delayResults = delayAnalyzer.calculateAverageDelays(visits);
        System.out.println("Calculated " + delayResults.size() + " delay metrics");
        
        DraftAnomalyDetector anomalyDetector = new DraftAnomalyDetector();
        List<DraftAnomalyDetector.AnomalyResult> anomalies = 
            anomalyDetector.detectTopDraftAnomalies(pings, ports, 10);
        System.out.println("Detected " + anomalies.size() + " draft anomalies");
        
        Path outputPath = Paths.get(OUTPUT_DIR).toAbsolutePath().normalize();
        Files.createDirectories(outputPath);
        
        writeDelayResults(outputPath.resolve("anchor_to_berth_delays.csv"), delayResults);
        writeAnomalyResults(outputPath.resolve("draft_anomalies.csv"), anomalies);
        
        System.out.println("Output written to: " + outputPath);
    }
    
    private void writeDelayResults(Path filePath, List<AnchorToBerthAnalyzer.DelayResult> results) 
            throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write("port_id,year,month,average_delay_hours,visit_count\n");
            for (AnchorToBerthAnalyzer.DelayResult result : results) {
                writer.write(String.format("%s,%d,%d,%.2f,%d\n",
                    result.getPortId(),
                    result.getYear(),
                    result.getMonth(),
                    result.getAverageDelayHours(),
                    result.getVisitCount()));
            }
        }
        System.out.println("Wrote delay results to: " + filePath);
    }
    
    private void writeAnomalyResults(Path filePath, List<DraftAnomalyDetector.AnomalyResult> results) 
            throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write("vessel_id,draft_change_meters,draft_before_meters,draft_after_meters,latitude,longitude\n");
            for (DraftAnomalyDetector.AnomalyResult result : results) {
                writer.write(String.format("%s,%.2f,%.2f,%.2f,%.6f,%.6f\n",
                    result.getVesselId(),
                    result.getDraftChange(),
                    result.getDraftBefore(),
                    result.getDraftAfter(),
                    result.getLatitude(),
                    result.getLongitude()));
            }
        }
        System.out.println("Wrote anomaly results to: " + filePath);
    }
}
