package com.smartcampus.resource;

import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.repository.RoomRepository;
import com.smartcampus.repository.SensorRepository;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JAX-RS resource class managing the /api/v1/sensors collection.
 * Supports listing (with optional type filtering), creation with referential integrity,
 * and sub-resource delegation to SensorReadingResource for readings.
 */
@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
public class SensorResource {

    private final SensorRepository sensorRepo = SensorRepository.getInstance();
    private final RoomRepository roomRepo = RoomRepository.getInstance();

    /**
     * GET /api/v1/sensors — List all sensors.
     * Supports an optional query parameter 'type' to filter by sensor category.
     * Example: GET /api/v1/sensors?type=CO2
     */
    @GET
    public Response getAllSensors(@QueryParam("type") String type) {
        List<Sensor> sensors;
        if (type != null && !type.isBlank()) {
            sensors = sensorRepo.findByType(type);
        } else {
            sensors = sensorRepo.findAll();
        }
        return Response.ok(sensors).build();
    }

    /**
     * GET /api/v1/sensors/{sensorId} — Fetch a specific sensor by ID.
     */
    @GET
    @Path("/{sensorId}")
    public Response getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = sensorRepo.findById(sensorId);
        if (sensor == null) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", "Not Found");
            error.put("status", 404);
            error.put("message", "Sensor with id '" + sensorId + "' was not found.");
            return Response.status(Response.Status.NOT_FOUND).entity(error).build();
        }
        return Response.ok(sensor).build();
    }

    /**
     * POST /api/v1/sensors — Register a new sensor.
     * The roomId in the request body must reference an existing room (referential integrity).
     * On success, the sensor ID is also added to the parent Room's sensorIds list.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createSensor(Sensor sensor) {
        if (sensor.getId() == null || sensor.getId().isBlank()) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", "Bad Request");
            error.put("status", 400);
            error.put("message", "Sensor id is required.");
            return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
        }

        // Dependency validation: the referenced room must exist
        if (sensor.getRoomId() == null || !roomRepo.exists(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException(
                    "The roomId '" + sensor.getRoomId() + "' does not reference an existing room. "
                    + "Please create the room first or provide a valid roomId.");
        }

        if (sensorRepo.exists(sensor.getId())) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", "Conflict");
            error.put("status", 409);
            error.put("message", "Sensor with id '" + sensor.getId() + "' already exists.");
            return Response.status(Response.Status.CONFLICT).entity(error).build();
        }

        sensorRepo.save(sensor);

        // Link the sensor to its parent room
        Room room = roomRepo.findById(sensor.getRoomId());
        if (room != null && !room.getSensorIds().contains(sensor.getId())) {
            room.getSensorIds().add(sensor.getId());
        }

        return Response.status(Response.Status.CREATED).entity(sensor).build();
    }

    /**
     * Sub-resource locator: delegates /api/v1/sensors/{sensorId}/readings
     * to a dedicated SensorReadingResource instance.
     * This implements the Sub-Resource Locator pattern from JAX-RS.
     */
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingsSubResource(@PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId);
    }
}
