package com.logiwhale.pipeline.model;

import java.time.Instant;

public class PortVisit {
    private final String vesselId;
    private final String portId;
    private final Instant entryTime;
    private final Instant exitTime;
    private final double durationHours;

    public PortVisit(String vesselId, String portId, Instant entryTime, Instant exitTime) {
        this.vesselId = vesselId;
        this.portId = portId;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
        this.durationHours = (exitTime.getEpochSecond() - entryTime.getEpochSecond()) / 3600.0;
    }

    public String getVesselId() {
        return vesselId;
    }

    public String getPortId() {
        return portId;
    }

    public Instant getEntryTime() {
        return entryTime;
    }

    public Instant getExitTime() {
        return exitTime;
    }

    public double getDurationHours() {
        return durationHours;
    }

    @Override
    public String toString() {
        return "PortVisit{" +
                "vesselId='" + vesselId + '\'' +
                ", portId='" + portId + '\'' +
                ", entryTime=" + entryTime +
                ", exitTime=" + exitTime +
                ", durationHours=" + durationHours +
                '}';
    }
}
