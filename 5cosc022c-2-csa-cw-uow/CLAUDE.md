# Smart Campus API

## Project Overview

A JAX-RS RESTful API for managing campus rooms, sensors, and sensor readings.

**Tech Stack:** Java 17, JAX-RS (Jersey 3.1.5), Grizzly HTTP Server, Jackson, Maven

## Architecture

- **In-memory storage** via singleton repositories with `ConcurrentHashMap`
- **Per-request resource lifecycle** (default JAX-RS behaviour)
- All responses are JSON (`application/json`)
- Base URI: `http://localhost:8080/api/v1`

## Key Files

```
src/main/java/com/smartcampus/
├── Main.java                          # Server entry point
├── SmartCampusApplication.java        # @ApplicationPath("/api/v1")
├── model/                            # Room, Sensor, SensorReading POJOs
├── repository/                       # Singleton in-memory stores
├── resource/                         # JAX-RS resource classes
│   ├── DiscoveryResource.java        # GET /api/v1
│   ├── SensorRoom.java              # /api/v1/rooms
│   ├── SensorResource.java          # /api/v1/sensors
│   └── SensorReadingResource.java   # Sub-resource for readings
└── exception/                        # Custom exceptions + ExceptionMappers
```

## Build & Run

```bash
mvn clean package
java -jar target/smartcampus-api-1.0-SNAPSHOT.jar
```

## Non-Negotiables

- Do not introduce a database — the spec requires in-memory storage
- Keep the same resource class names as the spec: `SensorRoom`, `SensorResource`, `SensorReadingResource`
- All error responses must be JSON (never expose raw Java stack traces)
- The DELETE on rooms must check for active sensors before allowing deletion
- POST to sensors must verify that roomId references an existing room
- POST to readings must reject sensors in MAINTENANCE status
- POST to readings must update the parent sensor's `currentValue`
