package com.smartcampus.exception;

/**
 * Thrown when a client attempts to POST a reading to a sensor
 * that is currently in "MAINTENANCE" status.
 * Maps to HTTP 403 Forbidden.
 */
public class SensorUnavailableException extends RuntimeException {

    public SensorUnavailableException(String message) {
        super(message);
    }
}
