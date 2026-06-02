package com.logiwhale.pipeline.model;

import java.time.Instant;

public class VesselPing {
    private final String vesselId;
    private final Instant timestamp;
    private final double latitude;
    private final double longitude;
    private final double currentDraftMeters;
    private final double speedKnots;

    public VesselPing(String vesselId, Instant timestamp, double latitude, double longitude,
                     double currentDraftMeters, double speedKnots) {
        this.vesselId = vesselId;
        this.timestamp = timestamp;
        this.latitude = latitude;
        this.longitude = longitude;
        this.currentDraftMeters = currentDraftMeters;
        this.speedKnots = speedKnots;
    }

    public String getVesselId() {
        return vesselId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getCurrentDraftMeters() {
        return currentDraftMeters;
    }

    public double getSpeedKnots() {
        return speedKnots;
    }

    @Override
    public String toString() {
        return "VesselPing{" +
                "vesselId='" + vesselId + '\'' +
                ", timestamp=" + timestamp +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                ", currentDraftMeters=" + currentDraftMeters +
                ", speedKnots=" + speedKnots +
                '}';
    }
}
