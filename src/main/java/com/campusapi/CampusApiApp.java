package com.campusapi;

import javax.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;

@ApplicationPath("/api/v1")
public class CampusApiApp extends ResourceConfig {
    public CampusApiApp() {
        packages("com.campusapi");
    }
}