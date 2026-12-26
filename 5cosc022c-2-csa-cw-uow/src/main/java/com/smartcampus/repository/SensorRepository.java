package com.smartcampus.repository;

import com.smartcampus.model.Sensor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Thread-safe, in-memory store for Sensor entities.
 */
public class SensorRepository {

    private static final SensorRepository INSTANCE = new SensorRepository();
    private final Map<String, Sensor> sensors = new ConcurrentHashMap<>();

    private SensorRepository() {
    }

    public static SensorRepository getInstance() {
        return INSTANCE;
    }

    public List<Sensor> findAll() {
        return new ArrayList<>(sensors.values());
    }

    public List<Sensor> findByType(String type) {
        return sensors.values().stream()
                .filter(s -> s.getType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
    }

    public List<Sensor> findByRoomId(String roomId) {
        return sensors.values().stream()
                .filter(s -> roomId.equals(s.getRoomId()))
                .collect(Collectors.toList());
    }

    public Sensor findById(String id) {
        return sensors.get(id);
    }

    public void save(Sensor sensor) {
        sensors.put(sensor.getId(), sensor);
    }

    public Sensor delete(String id) {
        return sensors.remove(id);
    }

    public boolean exists(String id) {
        return sensors.containsKey(id);
    }
}
