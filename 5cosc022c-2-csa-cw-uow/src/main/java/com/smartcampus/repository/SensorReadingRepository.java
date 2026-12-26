package com.smartcampus.repository;

import com.smartcampus.model.SensorReading;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe, in-memory store for SensorReading entities.
 * Readings are keyed by sensorId, with each sensor having a list of historical readings.
 */
public class SensorReadingRepository {

    private static final SensorReadingRepository INSTANCE = new SensorReadingRepository();
    private final Map<String, List<SensorReading>> readings = new ConcurrentHashMap<>();

    private SensorReadingRepository() {
    }

    public static SensorReadingRepository getInstance() {
        return INSTANCE;
    }

    public List<SensorReading> findBySensorId(String sensorId) {
        return readings.getOrDefault(sensorId, new ArrayList<>());
    }

    public void save(String sensorId, SensorReading reading) {
        readings.computeIfAbsent(sensorId, k -> new ArrayList<>()).add(reading);
    }
}
