package com.campusapi.exception;

public class RoomNotEmptyException extends RuntimeException {
    private final int roomId;

    public RoomNotEmptyException(int roomId) {
        super("Room " + roomId + " cannot be deleted as it still has sensors assigned to it.");
        this.roomId = roomId;
    }

    public int getRoomId() {
        return roomId;
    }
}
