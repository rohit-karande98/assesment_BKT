package com.logiwhale.pipeline.transformation;

import com.logiwhale.pipeline.model.Port;
import com.logiwhale.pipeline.model.PortVisit;
import com.logiwhale.pipeline.model.VesselPing;

import java.time.Instant;
import java.util.*;

public class PortVisitDetector {
    private final List<Port> ports;
    
    public PortVisitDetector(List<Port> ports) {
        this.ports = ports;
    }
    
    public List<PortVisit> detectPortVisits(List<VesselPing> pings) {
        List<PortVisit> visits = new ArrayList<>();
        
        if (pings.isEmpty()) {
            return visits;
        }
        
        // Sort pings by timestamp for each vessel
        Map<String, List<VesselPing>> pingsByVessel = groupPingsByVessel(pings);
        
        for (List<VesselPing> vesselPings : pingsByVessel.values()) {
            vesselPings.sort(Comparator.comparing(VesselPing::getTimestamp));
            visits.addAll(detectVisitsForVessel(vesselPings));
        }
        
        return visits;
    }
    
    private Map<String, List<VesselPing>> groupPingsByVessel(List<VesselPing> pings) {
        Map<String, List<VesselPing>> grouped = new HashMap<>();
        for (VesselPing ping : pings) {
            grouped.computeIfAbsent(ping.getVesselId(), k -> new ArrayList<>()).add(ping);
        }
        return grouped;
    }
    
    private List<PortVisit> detectVisitsForVessel(List<VesselPing> vesselPings) {
        List<PortVisit> visits = new ArrayList<>();
        
        String currentPortId = null;
        Instant entryTime = null;
        
        for (VesselPing ping : vesselPings) {
            String portIdAtPing = findPortContaining(ping);
            
            if (portIdAtPing != null && !portIdAtPing.equals(currentPortId)) {
                // Entering a port (or switching ports)
                if (currentPortId != null && entryTime != null) {
                    // Exiting previous port
                    visits.add(new PortVisit(ping.getVesselId(), currentPortId, entryTime, ping.getTimestamp()));
                }
                currentPortId = portIdAtPing;
                entryTime = ping.getTimestamp();
            } else if (portIdAtPing == null && currentPortId != null) {
                // Exiting port
                visits.add(new PortVisit(ping.getVesselId(), currentPortId, entryTime, ping.getTimestamp()));
                currentPortId = null;
                entryTime = null;
            }
        }
        
        // Handle case where vessel is still in port at end of data
        if (currentPortId != null && entryTime != null && !vesselPings.isEmpty()) {
            VesselPing lastPing = vesselPings.get(vesselPings.size() - 1);
            visits.add(new PortVisit(lastPing.getVesselId(), currentPortId, entryTime, lastPing.getTimestamp()));
        }
        
        return visits;
    }
    
    private String findPortContaining(VesselPing ping) {
        for (Port port : ports) {
            if (port.contains(ping.getLatitude(), ping.getLongitude())) {
                return port.getPortId();
            }
        }
        return null;
    }
}
