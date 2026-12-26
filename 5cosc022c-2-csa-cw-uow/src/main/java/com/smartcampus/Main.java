package com.smartcampus;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

import java.net.URI;

/**
 * Main entry point that starts the Grizzly embedded HTTP server
 * with the Jersey application deployed at http://localhost:8080/api/v1.
 */
public class Main {

    public static final String BASE_URI = "http://localhost:8080/api/v1/";

    public static HttpServer startServer() {
        // Scan the com.smartcampus package for JAX-RS resources and providers
        final ResourceConfig config = new ResourceConfig()
                .packages("com.smartcampus")
                .register(JacksonFeature.class);
        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), config);
    }

    public static void main(String[] args) {
        final HttpServer server = startServer();
        System.out.println("==============================================");
        System.out.println("  Smart Campus API is running!");
        System.out.println("  Base URI : " + BASE_URI);
        System.out.println("  Discovery: " + BASE_URI);
        System.out.println("  Rooms    : " + BASE_URI + "rooms");
        System.out.println("  Sensors  : " + BASE_URI + "sensors");
        System.out.println("==============================================");
        System.out.println("Press Ctrl+C to stop the server...");

        // Register a shutdown hook so the server stops cleanly on SIGINT / Ctrl+C
        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdownNow));

        // Block the main thread indefinitely until the process is killed
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            server.shutdownNow();
        }
    }
}
