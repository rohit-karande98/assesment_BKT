package com.logiwhale.pipeline.analytics;

import com.logiwhale.pipeline.model.PortVisit;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AnchorToBerthAnalyzerTest {
    
    @Test
    void testCalculateAverageDelays() {
        List<PortVisit> visits = new ArrayList<>();
        Instant t1 = Instant.parse("2026-05-01T06:00:00Z");
        Instant t2 = Instant.parse("2026-05-01T10:00:00Z");
        Instant t3 = Instant.parse("2026-05-01T12:00:00Z");
        Instant t4 = Instant.parse("2026-05-01T18:00:00Z");
        
        visits.add(new PortVisit("vessel_01", "P_NYC", t1, t2));
        visits.add(new PortVisit("vessel_02", "P_NYC", t3, t4));
        
        AnchorToBerthAnalyzer analyzer = new AnchorToBerthAnalyzer();
        List<AnchorToBerthAnalyzer.DelayResult> results = analyzer.calculateAverageDelays(visits);
        
        assertEquals(1, results.size());
        assertEquals("P_NYC", results.get(0).getPortId());
        assertEquals(2026, results.get(0).getYear());
        assertEquals(5, results.get(0).getMonth());
        assertEquals(5.0, results.get(0).getAverageDelayHours(), 0.01);
        assertEquals(2, results.get(0).getVisitCount());
    }
    
    @Test
    void testCalculateAverageDelaysEmpty() {
        List<PortVisit> visits = new ArrayList<>();
        
        AnchorToBerthAnalyzer analyzer = new AnchorToBerthAnalyzer();
        List<AnchorToBerthAnalyzer.DelayResult> results = analyzer.calculateAverageDelays(visits);
        
        assertTrue(results.isEmpty());
    }
}
