package com.logiwhale.pipeline.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PortTest {
    
    @Test
    void testPortCreation() {
        Port port = new Port("P_NYC", "Port of New York", 40.50, 40.80, -74.20, -73.90, 2500);
        
        assertEquals("P_NYC", port.getPortId());
        assertEquals("Port of New York", port.getPortName());
        assertEquals(40.50, port.getLatMin());
        assertEquals(40.80, port.getLatMax());
        assertEquals(-74.20, port.getLonMin());
        assertEquals(-73.90, port.getLonMax());
        assertEquals(2500, port.getDailyBerthCost());
    }
    
    @Test
    void testContainsInside() {
        Port port = new Port("P_NYC", "Port of New York", 40.50, 40.80, -74.20, -73.90, 2500);
        
        assertTrue(port.contains(40.65, -74.05));
        assertTrue(port.contains(40.50, -74.20));
        assertTrue(port.contains(40.80, -73.90));
    }
    
    @Test
    void testContainsOutside() {
        Port port = new Port("P_NYC", "Port of New York", 40.50, 40.80, -74.20, -73.90, 2500);
        
        assertFalse(port.contains(40.49, -74.05));
        assertFalse(port.contains(40.81, -74.05));
        assertFalse(port.contains(40.65, -74.21));
        assertFalse(port.contains(40.65, -73.89));
    }
}
