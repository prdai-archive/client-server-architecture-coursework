package com.smartcampus;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * JAX-RS Application subclass that sets the base URI for all resources.
 * The @ApplicationPath annotation establishes "/api/v1" as the versioned entry point.
 */
@ApplicationPath("/api/v1")
public class SmartCampusApplication extends Application {
    // JAX-RS will auto-discover resource and provider classes in the same package tree.
}
