package com.logiwhale.pipeline.analytics;

import com.logiwhale.pipeline.model.PortVisit;
import com.logiwhale.pipeline.model.VesselPing;

import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class AnchorToBerthAnalyzer {
    
    public static class DelayResult {
        private final String portId;
        private final int year;
        private final int month;
        private final double averageDelayHours;
        private final int visitCount;
        
        public DelayResult(String portId, int year, int month, double averageDelayHours, int visitCount) {
            this.portId = portId;
            this.year = year;
            this.month = month;
            this.averageDelayHours = averageDelayHours;
            this.visitCount = visitCount;
        }
        
        public String getPortId() { return portId; }
        public int getYear() { return year; }
        public int getMonth() { return month; }
        public double getAverageDelayHours() { return averageDelayHours; }
        public int getVisitCount() { return visitCount; }
    }
    
    public List<DelayResult> calculateAverageDelays(List<PortVisit> visits) {
        Map<String, Map<YearMonth, List<Double>>> delaysByPortAndMonth = new HashMap<>();
        
        for (PortVisit visit : visits) {
            String portId = visit.getPortId();
            YearMonth yearMonth = YearMonth.from(visit.getEntryTime().atZone(java.time.ZoneOffset.UTC));
            double delayHours = visit.getDurationHours();
            
            delaysByPortAndMonth
                .computeIfAbsent(portId, k -> new HashMap<>())
                .computeIfAbsent(yearMonth, k -> new ArrayList<>())
                .add(delayHours);
        }
        
        List<DelayResult> results = new ArrayList<>();
        for (Map.Entry<String, Map<YearMonth, List<Double>>> portEntry : delaysByPortAndMonth.entrySet()) {
            String portId = portEntry.getKey();
            for (Map.Entry<YearMonth, List<Double>> monthEntry : portEntry.getValue().entrySet()) {
                YearMonth yearMonth = monthEntry.getKey();
                List<Double> delays = monthEntry.getValue();
                
                double averageDelay = delays.stream()
                    .mapToDouble(d -> d)
                    .average()
                    .orElse(0.0);
                
                results.add(new DelayResult(portId, yearMonth.getYear(), yearMonth.getMonthValue(), 
                                          averageDelay, delays.size()));
            }
        }
        
        results.sort(Comparator.comparing(DelayResult::getPortId)
                              .thenComparing(DelayResult::getYear)
                              .thenComparing(DelayResult::getMonth));
        
        return results;
    }
}
