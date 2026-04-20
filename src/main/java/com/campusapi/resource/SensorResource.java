package com.campusapi.resource;

import com.campusapi.exception.LinkedResourceNotFoundException;
import com.campusapi.model.Room;
import com.campusapi.model.Sensor;
import com.campusapi.store.CampusDataStore;
import com.campusapi.subresource.SensorReadingResource;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Path("/sensors")
public class SensorResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllSensors(@QueryParam("type") String type) {
        List<Sensor> sensors = new ArrayList<>(CampusDataStore.SENSORS);
        if (type != null && !type.isEmpty()) {
            List<Sensor> filtered = new ArrayList<>();
            for (Sensor s : sensors) {
                if (s.getType() != null && s.getType().equalsIgnoreCase(type)) {
                    filtered.add(s);
                }
            }
            return Response.ok(filtered).build();
        }
        return Response.ok(sensors).build();
    }

    @GET
    @Path("/{sensorId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSensorById(@PathParam("sensorId") int sensorId) {
        for (Sensor s : CampusDataStore.SENSORS) {
            if (s.getSensorId() == sensorId) {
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
    public Response addSensor(@Context UriInfo uriInfo, Sensor sensor) {
        // Verify the referenced room exists before registering the sensor.
        // If not, throw - the LinkedResourceNotFoundExceptionMapper will return a 422.
        boolean roomExists = false;
        for (Room r : CampusDataStore.ROOMS) {
            if (r.getRoomId() == sensor.getRoomId()) {
                roomExists = true;
                break;
            }
        }
        if (!roomExists) {
            throw new LinkedResourceNotFoundException(
                "Room with id " + sensor.getRoomId() + " does not exist. Cannot register sensor."
            );
        }

        int maxId = 0;
        for (Sensor s : CampusDataStore.SENSORS) {
            if (s.getSensorId() > maxId) maxId = s.getSensorId();
        }
        sensor.setSensorId(maxId + 1);
        CampusDataStore.SENSORS.add(sensor);

        // Build Location header pointing to the newly created resource
        URI location = uriInfo.getAbsolutePathBuilder()
                .path(String.valueOf(sensor.getSensorId()))
                .build();
        return Response.created(location).entity(sensor).build();
    }

    @PUT
    @Path("/{sensorId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateSensor(@PathParam("sensorId") int sensorId, Sensor updatedSensor) {
        for (int i = 0; i < CampusDataStore.SENSORS.size(); i++) {
            Sensor s = CampusDataStore.SENSORS.get(i);
            if (s.getSensorId() == sensorId) {
                updatedSensor.setSensorId(sensorId);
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
    public Response deleteSensor(@PathParam("sensorId") int sensorId) {
        boolean removed = CampusDataStore.SENSORS.removeIf(
                s -> s.getSensorId() == sensorId);
        if (removed) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\":\"Sensor not found\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    // Sub-resource locator - delegates routing to SensorReadingResource
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource() {
        return new SensorReadingResource();
    }
}