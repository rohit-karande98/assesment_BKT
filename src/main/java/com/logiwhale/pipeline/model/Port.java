package com.logiwhale.pipeline.model;

public class Port {
    private final String portId;
    private final String portName;
    private final double latMin;
    private final double latMax;
    private final double lonMin;
    private final double lonMax;
    private final int dailyBerthCost;

    public Port(String portId, String portName, double latMin, double latMax, 
                double lonMin, double lonMax, int dailyBerthCost) {
        this.portId = portId;
        this.portName = portName;
        this.latMin = latMin;
        this.latMax = latMax;
        this.lonMin = lonMin;
        this.lonMax = lonMax;
        this.dailyBerthCost = dailyBerthCost;
    }

    public String getPortId() {
        return portId;
    }

    public String getPortName() {
        return portName;
    }

    public double getLatMin() {
        return latMin;
    }

    public double getLatMax() {
        return latMax;
    }

    public double getLonMin() {
        return lonMin;
    }

    public double getLonMax() {
        return lonMax;
    }

    public int getDailyBerthCost() {
        return dailyBerthCost;
    }

    public boolean contains(double latitude, double longitude) {
        return latitude >= latMin && latitude <= latMax &&
               longitude >= lonMin && longitude <= lonMax;
    }

    @Override
    public String toString() {
        return "Port{" +
                "portId='" + portId + '\'' +
                ", portName='" + portName + '\'' +
                ", latMin=" + latMin +
                ", latMax=" + latMax +
                ", lonMin=" + lonMin +
                ", lonMax=" + lonMax +
                ", dailyBerthCost=" + dailyBerthCost +
                '}';
    }
}
