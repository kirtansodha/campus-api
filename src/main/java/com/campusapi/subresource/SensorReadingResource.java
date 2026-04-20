package com.campusapi.subresource;

import com.campusapi.exception.SensorUnavailableException;
import com.campusapi.model.Sensor;
import com.campusapi.model.SensorReading;
import com.campusapi.store.CampusDataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public class SensorReadingResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getReadingsBySensor(@PathParam("sensorId") int sensorId) {
        List<SensorReading> result = new ArrayList<>();
        for (SensorReading r : CampusDataStore.READINGS) {
            if (r.getSensorId() == sensorId) {
                result.add(r);
            }
        }
        if (result.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"No readings found for this sensor\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
        return Response.ok(result).build();
    }

    @GET
    @Path("/{readingId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getReadingById(@PathParam("sensorId") int sensorId,
                                    @PathParam("readingId") int readingId) {
        for (SensorReading r : CampusDataStore.READINGS) {
            if (r.getReadingId() == readingId && r.getSensorId() == sensorId) {
                return Response.ok(r).build();
            }
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\":\"Reading not found\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(@Context UriInfo uriInfo,
                               @PathParam("sensorId") int sensorId,
                               SensorReading reading) {

        // Locate sensor by ID
        Sensor parentSensor = null;
        for (Sensor s : CampusDataStore.SENSORS) {
            if (s.getSensorId() == sensorId) {
                parentSensor = s;
                break;
            }
        }

        // Return 404 if sensor does not exist
        if (parentSensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Sensor not found\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }

        // Reject readings if sensor is under maintenance.
        // Throw the custom exception - our SensorUnavailableExceptionMapper returns 403.
        if ("MAINTENANCE".equalsIgnoreCase(parentSensor.getStatus())) {
            throw new SensorUnavailableException(sensorId);
        }

        // Assign next available ID and persist reading
        int maxId = 0;
        for (SensorReading r : CampusDataStore.READINGS) {
            if (r.getReadingId() > maxId) maxId = r.getReadingId();
        }
        reading.setReadingId(maxId + 1);
        reading.setSensorId(sensorId);

        // Side-effect: update parent sensor's currentValue to keep API data consistent
        parentSensor.setCurrentValue(reading.getValue());

        CampusDataStore.READINGS.add(reading);

        // Build Location header pointing to the newly created reading
        URI location = uriInfo.getAbsolutePathBuilder()
                .path(String.valueOf(reading.getReadingId()))
                .build();
        return Response.created(location).entity(reading).build();
    }

    @PUT
    @Path("/{readingId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateReading(@PathParam("sensorId") int sensorId,
                                   @PathParam("readingId") int readingId,
                                   SensorReading updatedReading) {
        for (int i = 0; i < CampusDataStore.READINGS.size(); i++) {
            SensorReading r = CampusDataStore.READINGS.get(i);
            if (r.getReadingId() == readingId && r.getSensorId() == sensorId) {
                updatedReading.setReadingId(readingId);
                updatedReading.setSensorId(sensorId);
                CampusDataStore.READINGS.set(i, updatedReading);
                return Response.ok(updatedReading).build();
            }
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\":\"Reading not found\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    @DELETE
    @Path("/{readingId}")
    public Response deleteReading(@PathParam("sensorId") int sensorId,
                                   @PathParam("readingId") int readingId) {
        boolean removed = CampusDataStore.READINGS.removeIf(
                r -> r.getReadingId() == readingId && r.getSensorId() == sensorId);
        if (removed) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\":\"Reading not found\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}