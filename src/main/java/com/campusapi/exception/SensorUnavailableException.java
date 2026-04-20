package com.campusapi.exception;

public class SensorUnavailableException extends RuntimeException {
    public SensorUnavailableException(int sensorId) {
        super("Sensor " + sensorId + " is currently under maintenance and cannot accept readings.");
    }
}
