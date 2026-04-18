package com.campusapi;

import org.glassfish.jersey.server.ResourceConfig;

public class CampusApiApp extends ResourceConfig {

    public CampusApiApp() {
        packages("com.campusapi");
    }
}
