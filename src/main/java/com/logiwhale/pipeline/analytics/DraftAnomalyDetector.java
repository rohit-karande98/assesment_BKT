package com.logiwhale.pipeline.analytics;

import com.logiwhale.pipeline.model.Port;
import com.logiwhale.pipeline.model.VesselPing;

import java.util.*;
import java.util.stream.Collectors;

public class DraftAnomalyDetector {
    
    public static class AnomalyResult {
        private final String vesselId;
        private final double draftChange;
        private final double draftBefore;
        private final double draftAfter;
        private final double latitude;
        private final double longitude;
        
        public AnomalyResult(String vesselId, double draftChange, double draftBefore, 
                           double draftAfter, double latitude, double longitude) {
            this.vesselId = vesselId;
            this.draftChange = draftChange;
            this.draftBefore = draftBefore;
            this.draftAfter = draftAfter;
            this.latitude = latitude;
            this.longitude = longitude;
        }
        
        public String getVesselId() { return vesselId; }
        public double getDraftChange() { return draftChange; }
        public double getDraftBefore() { return draftBefore; }
        public double getDraftAfter() { return draftAfter; }
        public double getLatitude() { return latitude; }
        public double getLongitude() { return longitude; }
    }
    
    public List<AnomalyResult> detectTopDraftAnomalies(List<VesselPing> pings, List<Port> ports, int topN) {
        List<AnomalyResult> allAnomalies = detectAnomalies(pings, ports);
        
        return allAnomalies.stream()
            .sorted(Comparator.comparing(AnomalyResult::getDraftChange).reversed())
            .limit(topN)
            .collect(Collectors.toList());
    }
    
    private List<AnomalyResult> detectAnomalies(List<VesselPing> pings, List<Port> ports) {
        List<AnomalyResult> anomalies = new ArrayList<>();
        
        // Group pings by vessel
        Map<String, List<VesselPing>> pingsByVessel = groupPingsByVessel(pings);
        
        for (List<VesselPing> vesselPings : pingsByVessel.values()) {
            vesselPings.sort(Comparator.comparing(VesselPing::getTimestamp));
            anomalies.addAll(detectAnomaliesForVessel(vesselPings, ports));
        }
        
        return anomalies;
    }
    
    private Map<String, List<VesselPing>> groupPingsByVessel(List<VesselPing> pings) {
        Map<String, List<VesselPing>> grouped = new HashMap<>();
        for (VesselPing ping : pings) {
            grouped.computeIfAbsent(ping.getVesselId(), k -> new ArrayList<>()).add(ping);
        }
        return grouped;
    }
    
    private List<AnomalyResult> detectAnomaliesForVessel(List<VesselPing> vesselPings, List<Port> ports) {
        List<AnomalyResult> anomalies = new ArrayList<>();
        
        if (vesselPings.size() < 2) {
            return anomalies;
        }
        
        // Calculate mean and standard deviation of draft changes
        List<Double> draftChanges = new ArrayList<>();
        for (int i = 1; i < vesselPings.size(); i++) {
            VesselPing prev = vesselPings.get(i - 1);
            VesselPing curr = vesselPings.get(i);
            
            // Only consider changes outside port zones
            if (!isInsideAnyPort(curr, ports) && !isInsideAnyPort(prev, ports)) {
                double change = Math.abs(curr.getCurrentDraftMeters() - prev.getCurrentDraftMeters());
                draftChanges.add(change);
            }
        }
        
        if (draftChanges.isEmpty()) {
            return anomalies;
        }
        
        double mean = draftChanges.stream().mapToDouble(d -> d).average().orElse(0.0);
        double stdDev = calculateStandardDeviation(draftChanges, mean);
        
        // Identify anomalies (changes > 2 standard deviations from mean)
        double threshold = mean + 2 * stdDev;
        
        for (int i = 1; i < vesselPings.size(); i++) {
            VesselPing prev = vesselPings.get(i - 1);
            VesselPing curr = vesselPings.get(i);
            
            if (!isInsideAnyPort(curr, ports) && !isInsideAnyPort(prev, ports)) {
                double change = Math.abs(curr.getCurrentDraftMeters() - prev.getCurrentDraftMeters());
                if (change > threshold && change > 0.1) { // Minimum 0.1m change to avoid noise
                    anomalies.add(new AnomalyResult(
                        curr.getVesselId(),
                        change,
                        prev.getCurrentDraftMeters(),
                        curr.getCurrentDraftMeters(),
                        curr.getLatitude(),
                        curr.getLongitude()
                    ));
                }
            }
        }
        
        return anomalies;
    }
    
    private boolean isInsideAnyPort(VesselPing ping, List<Port> ports) {
        for (Port port : ports) {
            if (port.contains(ping.getLatitude(), ping.getLongitude())) {
                return true;
            }
        }
        return false;
    }
    
    private double calculateStandardDeviation(List<Double> values, double mean) {
        double sumSquaredDiffs = values.stream()
            .mapToDouble(v -> Math.pow(v - mean, 2))
            .sum();
        return Math.sqrt(sumSquaredDiffs / values.size());
    }
}
