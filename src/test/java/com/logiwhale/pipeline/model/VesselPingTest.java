package com.logiwhale.pipeline.model;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class VesselPingTest {
    
    @Test
    void testVesselPingCreation() {
        Instant timestamp = Instant.parse("2026-05-01T06:00:00Z");
        VesselPing ping = new VesselPing("vessel_01", timestamp, 30.0, -45.0, 14.5, 18.2);
        
        assertEquals("vessel_01", ping.getVesselId());
        assertEquals(timestamp, ping.getTimestamp());
        assertEquals(30.0, ping.getLatitude());
        assertEquals(-45.0, ping.getLongitude());
        assertEquals(14.5, ping.getCurrentDraftMeters());
        assertEquals(18.2, ping.getSpeedKnots());
    }
}
