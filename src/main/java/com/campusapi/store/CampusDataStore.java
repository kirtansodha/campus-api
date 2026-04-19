package com.campusapi.store;

import com.campusapi.model.Room;
import com.campusapi.model.Sensor;
import com.campusapi.model.SensorReading;
import java.util.ArrayList;
import java.util.List;

public class CampusDataStore {

    public static final List<Room> ROOMS = new ArrayList<>();
    public static final List<Sensor> SENSORS = new ArrayList<>();
    public static final List<SensorReading> READINGS = new ArrayList<>();

    static {
        // Seed initial rooms
        ROOMS.add(new Room(1, "Lab A101", "Building A, Floor 1", 30));
        ROOMS.add(new Room(2, "Lecture Hall B201", "Building B, Floor 2", 120));
        ROOMS.add(new Room(3, "Library Reading Room", "Building C, Floor 1", 50));

        // Seed initial sensors
        SENSORS.add(new Sensor(1, 1, "temperature", "Celsius", "active"));
        SENSORS.add(new Sensor(2, 1, "humidity", "Percent", "active"));
        SENSORS.add(new Sensor(3, 2, "temperature", "Celsius", "inactive"));
        SENSORS.add(new Sensor(4, 3, "CO2", "PPM", "active"));


        // Seed initial readings
        READINGS.add(new SensorReading(1, 1, 22.5, "Celsius", "2025-04-17T08:00:00"));
        READINGS.add(new SensorReading(2, 1, 23.1, "Celsius", "2025-04-17T09:00:00"));
        READINGS.add(new SensorReading(3, 2, 45.0, "Percent", "2025-04-17T08:00:00"));
        READINGS.add(new SensorReading(4, 3, 21.8, "Celsius", "2025-04-17T08:00:00"));
        READINGS.add(new SensorReading(5, 4, 412.0, "PPM", "2025-04-17T08:00:00"));

    }
}
