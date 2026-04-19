package com.campusapi.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Sensor {

    private int sensorId;
    private int roomId;
    private String type;
    private String unit;
    private String status;
    private double currentValue;

    public Sensor() {}

    public Sensor(int sensorId, int roomId, String type, String unit, String status) {
        this.sensorId = sensorId;
        this.roomId = roomId;
        this.type = type;
        this.unit = unit;
        this.status = status;
    }

    public int getSensorId() { return sensorId; }
    public void setSensorId(int sensorId) { this.sensorId = sensorId; }
    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getCurrentValue() { return currentValue;}    
    public void setCurrentValue(double currentValue) { this.currentValue = currentValue;}
}
