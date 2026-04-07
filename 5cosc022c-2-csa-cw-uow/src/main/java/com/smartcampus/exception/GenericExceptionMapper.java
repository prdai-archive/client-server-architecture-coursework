package com.smartcampus.exception;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global "catch-all" ExceptionMapper that intercepts any unhandled Throwable
 * (e.g., NullPointerException, IndexOutOfBoundsException) and returns a safe
 * HTTP 500 Internal Server Error without exposing internal Java stack traces.
 */
@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable exception) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("error", "Internal Server Error");
        error.put("status", 500);
        error.put("message", "An unexpected error occurred. Please try again later.");

        // Log the actual error server-side for debugging
        System.err.println("Unhandled exception: " + exception.getClass().getName()
                + " - " + exception.getMessage());

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
