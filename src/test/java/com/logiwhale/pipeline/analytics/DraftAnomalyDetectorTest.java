package com.logiwhale.pipeline.analytics;

import com.logiwhale.pipeline.model.Port;
import com.logiwhale.pipeline.model.VesselPing;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DraftAnomalyDetectorTest {
    
    @Test
    void testDetectTopDraftAnomalies() {
        List<Port> ports = new ArrayList<>();
        ports.add(new Port("P_NYC", "Port of New York", 40.50, 40.80, -74.20, -73.90, 2500));
        
        List<VesselPing> pings = new ArrayList<>();
        Instant t1 = Instant.parse("2026-05-01T06:00:00Z");
        Instant t2 = Instant.parse("2026-05-01T07:00:00Z");
        Instant t3 = Instant.parse("2026-05-01T08:00:00Z");
        Instant t4 = Instant.parse("2026-05-01T09:00:00Z");
        
        pings.add(new VesselPing("vessel_01", t1, 30.0, -45.0, 10.0, 15.0));
        pings.add(new VesselPing("vessel_01", t2, 30.5, -45.5, 10.1, 15.0));
        pings.add(new VesselPing("vessel_01", t3, 31.0, -46.0, 10.0, 15.0));
        pings.add(new VesselPing("vessel_01", t4, 31.5, -46.5, 10.1, 15.0));
        
        DraftAnomalyDetector detector = new DraftAnomalyDetector();
        List<DraftAnomalyDetector.AnomalyResult> anomalies = detector.detectTopDraftAnomalies(pings, ports, 10);
        
        assertNotNull(anomalies);
    }
    
    @Test
    void testDetectTopDraftAnomaliesEmpty() {
        List<Port> ports = new ArrayList<>();
        List<VesselPing> pings = new ArrayList<>();
        
        DraftAnomalyDetector detector = new DraftAnomalyDetector();
        List<DraftAnomalyDetector.AnomalyResult> anomalies = detector.detectTopDraftAnomalies(pings, ports, 10);
        
        assertTrue(anomalies.isEmpty());
    }
}
