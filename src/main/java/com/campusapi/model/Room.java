package com.campusapi.model;

public class Room {

    private int roomId;
    private String name;
    private String location;
    private int capacity;

    // Default constructor required by Jackson for JSON deserialisation
    public Room() {}

    public Room(int roomId, String name, String location, int capacity) {
        this.roomId = roomId;
        this.name = name;
        this.location = location;
        this.capacity = capacity;
    }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
}
