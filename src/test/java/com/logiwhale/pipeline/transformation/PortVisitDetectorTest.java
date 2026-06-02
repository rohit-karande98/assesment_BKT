package com.logiwhale.pipeline.transformation;

import com.logiwhale.pipeline.model.Port;
import com.logiwhale.pipeline.model.PortVisit;
import com.logiwhale.pipeline.model.VesselPing;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PortVisitDetectorTest {
    
    @Test
    void testDetectPortVisits() {
        List<Port> ports = new ArrayList<>();
        ports.add(new Port("P_NYC", "Port of New York", 40.50, 40.80, -74.20, -73.90, 2500));
        
        List<VesselPing> pings = new ArrayList<>();
        Instant t1 = Instant.parse("2026-05-01T06:00:00Z");
        Instant t2 = Instant.parse("2026-05-01T08:00:00Z");
        Instant t3 = Instant.parse("2026-05-01T10:00:00Z");
        Instant t4 = Instant.parse("2026-05-01T12:00:00Z");
        
        pings.add(new VesselPing("vessel_01", t1, 40.60, -74.10, 14.5, 10.0));
        pings.add(new VesselPing("vessel_01", t2, 40.65, -74.05, 14.5, 0.0));
        pings.add(new VesselPing("vessel_01", t3, 40.70, -74.00, 14.5, 0.0));
        pings.add(new VesselPing("vessel_01", t4, 41.00, -75.00, 14.5, 15.0));
        
        PortVisitDetector detector = new PortVisitDetector(ports);
        List<PortVisit> visits = detector.detectPortVisits(pings);
        
        assertEquals(1, visits.size());
        assertEquals("vessel_01", visits.get(0).getVesselId());
        assertEquals("P_NYC", visits.get(0).getPortId());
        assertEquals(t1, visits.get(0).getEntryTime());
        assertEquals(t4, visits.get(0).getExitTime());
    }
    
    @Test
    void testDetectPortVisitsEmpty() {
        List<Port> ports = new ArrayList<>();
        List<VesselPing> pings = new ArrayList<>();
        
        PortVisitDetector detector = new PortVisitDetector(ports);
        List<PortVisit> visits = detector.detectPortVisits(pings);
        
        assertTrue(visits.isEmpty());
    }
    
    @Test
    void testDetectPortVisitsUnsorted() {
        List<Port> ports = new ArrayList<>();
        ports.add(new Port("P_NYC", "Port of New York", 40.50, 40.80, -74.20, -73.90, 2500));
        
        List<VesselPing> pings = new ArrayList<>();
        Instant t1 = Instant.parse("2026-05-01T06:00:00Z");
        Instant t2 = Instant.parse("2026-05-01T08:00:00Z");
        Instant t3 = Instant.parse("2026-05-01T10:00:00Z");
        Instant t4 = Instant.parse("2026-05-01T12:00:00Z");
        
        pings.add(new VesselPing("vessel_01", t3, 40.70, -74.00, 14.5, 0.0));
        pings.add(new VesselPing("vessel_01", t1, 40.60, -74.10, 14.5, 10.0));
        pings.add(new VesselPing("vessel_01", t4, 41.00, -75.00, 14.5, 15.0));
        pings.add(new VesselPing("vessel_01", t2, 40.65, -74.05, 14.5, 0.0));
        
        PortVisitDetector detector = new PortVisitDetector(ports);
        List<PortVisit> visits = detector.detectPortVisits(pings);
        
        assertEquals(1, visits.size());
    }
}
