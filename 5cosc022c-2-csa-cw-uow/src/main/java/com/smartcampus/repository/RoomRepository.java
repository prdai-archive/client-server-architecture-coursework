package com.smartcampus.repository;

import com.smartcampus.model.Room;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe, in-memory store for Room entities.
 * Uses a singleton pattern so all resource classes share the same data.
 */
public class RoomRepository {

    private static final RoomRepository INSTANCE = new RoomRepository();
    private final Map<String, Room> rooms = new ConcurrentHashMap<>();

    private RoomRepository() {
    }

    public static RoomRepository getInstance() {
        return INSTANCE;
    }

    public List<Room> findAll() {
        return new ArrayList<>(rooms.values());
    }

    public Room findById(String id) {
        return rooms.get(id);
    }

    public void save(Room room) {
        rooms.put(room.getId(), room);
    }

    public Room delete(String id) {
        return rooms.remove(id);
    }

    public boolean exists(String id) {
        return rooms.containsKey(id);
    }
}
