package com.smartcampus.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Root "Discovery" endpoint at GET /api/v1.
 * Returns API metadata including version, contact details,
 * and a map of primary resource collection URIs (HATEOAS-style navigation).
 */
@Path("/")
public class DiscoveryResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getApiInfo() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("name", "Smart Campus Sensor & Room Management API");
        info.put("version", "1.0");
        info.put("description", "RESTful API for managing campus rooms, sensors, and sensor readings.");

        // Administrative contact details
        Map<String, String> contact = new LinkedHashMap<>();
        contact.put("name", "Smart Campus Dev Team");
        contact.put("email", "admin@smartcampus.ac.uk");
        info.put("contact", contact);

        // Resource map providing navigation links to primary collections
        Map<String, String> resources = new LinkedHashMap<>();
        resources.put("rooms", "/api/v1/rooms");
        resources.put("sensors", "/api/v1/sensors");
        info.put("resources", resources);

        return Response.ok(info).build();
    }
}
