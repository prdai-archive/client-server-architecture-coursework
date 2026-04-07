package com.smartcampus.resource;

import com.smartcampus.exception.SensorUnavailableException;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import com.smartcampus.repository.SensorReadingRepository;
import com.smartcampus.repository.SensorRepository;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Sub-resource class for managing sensor readings at
 * /api/v1/sensors/{sensorId}/readings.
 *
 * This class is NOT annotated with @Path at the class level because it is
 * instantiated via a sub-resource locator method in SensorResource.
 */
@Produces(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final String sensorId;
    private final SensorRepository sensorRepo = SensorRepository.getInstance();
    private final SensorReadingRepository readingRepo = SensorReadingRepository.getInstance();

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    /**
     * GET /api/v1/sensors/{sensorId}/readings — Retrieve all historical readings for a sensor.
     */
    @GET
    public Response getReadings() {
        Sensor sensor = sensorRepo.findById(sensorId);
        if (sensor == null) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", "Not Found");
            error.put("status", 404);
            error.put("message", "Sensor with id '" + sensorId + "' was not found.");
            return Response.status(Response.Status.NOT_FOUND).entity(error).build();
        }

        List<SensorReading> readings = readingRepo.findBySensorId(sensorId);
        return Response.ok(readings).build();
    }

    /**
     * POST /api/v1/sensors/{sensorId}/readings — Append a new reading.
     *
     * Side effect: updates the parent Sensor's currentValue field to keep
     * data consistency across the API.
     *
     * State constraint: if the sensor status is "MAINTENANCE", new readings
     * are rejected with HTTP 403 Forbidden.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading reading) {
        Sensor sensor = sensorRepo.findById(sensorId);
        if (sensor == null) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", "Not Found");
            error.put("status", 404);
            error.put("message", "Sensor with id '" + sensorId + "' was not found.");
            return Response.status(Response.Status.NOT_FOUND).entity(error).build();
        }

        // State constraint: MAINTENANCE sensors cannot accept readings
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                    "Sensor '" + sensorId + "' is currently in MAINTENANCE status and cannot accept new readings. "
                    + "Please wait until the sensor is back online.");
        }

        // Save the reading
        readingRepo.save(sensorId, reading);

        // Side effect: update the parent sensor's currentValue
        sensor.setCurrentValue(reading.getValue());

        return Response.status(Response.Status.CREATED).entity(reading).build();
    }
}
