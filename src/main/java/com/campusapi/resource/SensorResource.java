package com.campusapi.resource;

import com.campusapi.model.Sensor;
import com.campusapi.store.CampusDataStore;
import com.campusapi.subresource.SensorReadingResource;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

@Path("/rooms/{roomId}/sensors")
public class SensorResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSensorsByRoom(@PathParam("roomId") int roomId) {
        List<Sensor> result = new ArrayList<>();
        for (Sensor s : CampusDataStore.SENSORS) {
            if (s.getRoomId() == roomId) {
                result.add(s);
            }
        }
        if (result.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"No sensors found for this room\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
        return Response.ok(result).build();
    }

    @GET
    @Path("/{sensorId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSensorById(@PathParam("roomId") int roomId,
                                   @PathParam("sensorId") int sensorId) {
        for (Sensor s : CampusDataStore.SENSORS) {
            if (s.getSensorId() == sensorId && s.getRoomId() == roomId) {
                return Response.ok(s).build();
            }
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\":\"Sensor not found\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addSensor(@PathParam("roomId") int roomId, Sensor sensor) {
        int maxId = 0;
        for (Sensor s : CampusDataStore.SENSORS) {
            if (s.getSensorId() > maxId) maxId = s.getSensorId();
        }
        sensor.setSensorId(maxId + 1);
        sensor.setRoomId(roomId);
        CampusDataStore.SENSORS.add(sensor);
        return Response.status(Response.Status.CREATED).entity(sensor).build();
    }

    @PUT
    @Path("/{sensorId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateSensor(@PathParam("roomId") int roomId,
                                  @PathParam("sensorId") int sensorId,
                                  Sensor updatedSensor) {
        for (int i = 0; i < CampusDataStore.SENSORS.size(); i++) {
            Sensor s = CampusDataStore.SENSORS.get(i);
            if (s.getSensorId() == sensorId && s.getRoomId() == roomId) {
                updatedSensor.setSensorId(sensorId);
                updatedSensor.setRoomId(roomId);
                CampusDataStore.SENSORS.set(i, updatedSensor);
                return Response.ok(updatedSensor).build();
            }
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\":\"Sensor not found\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    @DELETE
    @Path("/{sensorId}")
    public Response deleteSensor(@PathParam("roomId") int roomId,
                                  @PathParam("sensorId") int sensorId) {
        boolean removed = CampusDataStore.SENSORS.removeIf(
                s -> s.getSensorId() == sensorId && s.getRoomId() == roomId);
        if (removed) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\":\"Sensor not found\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource() {
        return new SensorReadingResource();
    }
}
