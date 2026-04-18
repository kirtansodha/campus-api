package com.campusapi.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SensorReading {

    private int readingId;
    private int sensorId;
    private double value;
    private String unit;
    private String timestamp;

    public SensorReading() {}

    public SensorReading(int readingId, int sensorId, double value, String unit, String timestamp) {
        this.readingId = readingId;
        this.sensorId = sensorId;
        this.value = value;
        this.unit = unit;
        this.timestamp = timestamp;
    }

    public int getReadingId() { return readingId; }
    public void setReadingId(int readingId) { this.readingId = readingId; }
    public int getSensorId() { return sensorId; }
    public void setSensorId(int sensorId) { this.sensorId = sensorId; }
    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}
