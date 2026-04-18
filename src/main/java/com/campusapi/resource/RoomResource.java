package com.campusapi.resource;

import com.campusapi.model.Room;
import com.campusapi.store.CampusDataStore;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/rooms")
public class RoomResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Room> getAllRooms() {
        return CampusDataStore.ROOMS;
    }

    @GET
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRoomById(@PathParam("roomId") int roomId) {
        for (Room room : CampusDataStore.ROOMS) {
            if (room.getRoomId() == roomId) {
                return Response.ok(room).build();
            }
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\":\"Room not found\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addRoom(Room room) {
        int maxId = 0;
        for (Room r : CampusDataStore.ROOMS) {
            if (r.getRoomId() > maxId) maxId = r.getRoomId();
        }
        room.setRoomId(maxId + 1);
        CampusDataStore.ROOMS.add(room);
        return Response.status(Response.Status.CREATED).entity(room).build();
    }

    @PUT
    @Path("/{roomId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateRoom(@PathParam("roomId") int roomId, Room updatedRoom) {
        for (int i = 0; i < CampusDataStore.ROOMS.size(); i++) {
            if (CampusDataStore.ROOMS.get(i).getRoomId() == roomId) {
                updatedRoom.setRoomId(roomId);
                CampusDataStore.ROOMS.set(i, updatedRoom);
                return Response.ok(updatedRoom).build();
            }
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\":\"Room not found\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") int roomId) {
        boolean removed = CampusDataStore.ROOMS.removeIf(r -> r.getRoomId() == roomId);
        if (removed) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\":\"Room not found\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
