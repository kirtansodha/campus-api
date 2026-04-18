package com.campusapi.resource;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.HashMap;
import java.util.Map;

@Path("/info")
public class DiscoveryResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, String> getApiInfo() {
        Map<String, String> info = new HashMap<>();
        info.put("name", "Smart Campus API");
        info.put("version", "1.0");
        info.put("description", "A RESTful API for managing campus rooms, sensors and readings");
        info.put("rooms", "/api/v1/rooms");
        info.put("sensors", "/api/v1/rooms/{roomId}/sensors");
        info.put("readings", "/api/v1/rooms/{roomId}/sensors/{sensorId}/readings");
        return info;
    }
}
