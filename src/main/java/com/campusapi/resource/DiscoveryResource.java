package com.campusapi.resource;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.LinkedHashMap;
import java.util.Map;

@Path("/")
public class DiscoveryResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, Object> getApiInfo() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("name", "Smart Campus API");
        info.put("version", "1.0");
        info.put("description", "RESTful API for managing campus rooms, sensors and readings");

        Map<String, String> contact = new LinkedHashMap<>();
        contact.put("admin", "Kirtan Sodha");
        contact.put("email", "admin@smartcampus.example");
        info.put("contact", contact);

        Map<String, String> links = new LinkedHashMap<>();
        links.put("rooms", "/api/v1/rooms");
        links.put("sensors", "/api/v1/sensors");
        links.put("self", "/api/v1/");
        info.put("_links", links);

        return info;
    }
}
