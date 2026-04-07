package com.smartcampus.resource;

import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.model.Room;
import com.smartcampus.repository.RoomRepository;
import com.smartcampus.repository.SensorRepository;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JAX-RS resource class managing the /api/v1/rooms collection.
 * Supports listing, creation, retrieval, and deletion of rooms.
 */
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
public class SensorRoom {

    private final RoomRepository roomRepo = RoomRepository.getInstance();
    private final SensorRepository sensorRepo = SensorRepository.getInstance();

    /**
     * GET /api/v1/rooms — Return a list of all rooms.
     */
    @GET
    public Response getAllRooms() {
        List<Room> rooms = roomRepo.findAll();
        return Response.ok(rooms).build();
    }

    /**
     * GET /api/v1/rooms/{roomId} — Fetch detailed metadata for a specific room.
     */
    @GET
    @Path("/{roomId}")
    public Response getRoomById(@PathParam("roomId") String roomId) {
        Room room = roomRepo.findById(roomId);
        if (room == null) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", "Not Found");
            error.put("status", 404);
            error.put("message", "Room with id '" + roomId + "' was not found.");
            return Response.status(Response.Status.NOT_FOUND).entity(error).build();
        }
        return Response.ok(room).build();
    }

    /**
     * POST /api/v1/rooms — Create a new room.
     * Returns 201 Created with the created room entity on success.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createRoom(Room room) {
        if (room.getId() == null || room.getId().isBlank()) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", "Bad Request");
            error.put("status", 400);
            error.put("message", "Room id is required.");
            return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
        }
        if (roomRepo.exists(room.getId())) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", "Conflict");
            error.put("status", 409);
            error.put("message", "Room with id '" + room.getId() + "' already exists.");
            return Response.status(Response.Status.CONFLICT).entity(error).build();
        }
        roomRepo.save(room);
        return Response.status(Response.Status.CREATED).entity(room).build();
    }

    /**
     * DELETE /api/v1/rooms/{roomId} — Decommission a room.
     * Business logic: cannot delete if the room still has sensors assigned.
     * This operation is idempotent — deleting an already-removed room returns 204.
     */
    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = roomRepo.findById(roomId);

        // Idempotent: if room does not exist, treat as already deleted
        if (room == null) {
            return Response.noContent().build();
        }

        // Business logic constraint: block deletion if sensors are still assigned
        if (!sensorRepo.findByRoomId(roomId).isEmpty()) {
            throw new RoomNotEmptyException(
                    "Cannot delete room '" + roomId + "' because it still has active sensors assigned to it. "
                    + "Remove or reassign all sensors before decommissioning this room.");
        }

        roomRepo.delete(roomId);
        return Response.noContent().build();
    }
}
