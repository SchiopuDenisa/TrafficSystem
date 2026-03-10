package com.example.traffic;
import java.io.Serializable;

public class TrafficEvent implements Serializable {
    private int edgeId;
    private double speedFactor; // 1.0 = normal, 0.1 = traffic jam
    public TrafficEvent() {}

    public TrafficEvent(int edgeId, double speedFactor) {
        this.edgeId = edgeId;
        this.speedFactor = speedFactor;
    }

    public int getEdgeId() { return edgeId; }
    public void setEdgeId(int edgeId) { this.edgeId = edgeId; }
    public double getSpeedFactor() { return speedFactor; }
    public void setSpeedFactor(double speedFactor) { this.speedFactor = speedFactor; }
}