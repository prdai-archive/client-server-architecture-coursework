# Smart Campus Sensor & Room Management API

A RESTful API built with **JAX-RS (Jersey)** and **Grizzly** embedded HTTP server for managing campus rooms, sensors, and sensor readings.

## API Overview

| Resource | Path | Methods |
|----------|------|---------|
| Discovery | `/api/v1` | GET |
| Rooms | `/api/v1/rooms` | GET, POST |
| Room by ID | `/api/v1/rooms/{roomId}` | GET, DELETE |
| Sensors | `/api/v1/sensors` | GET, POST |
| Sensor by ID | `/api/v1/sensors/{sensorId}` | GET |
| Sensor Readings | `/api/v1/sensors/{sensorId}/readings` | GET, POST |

### Error Handling

| HTTP Status | Exception | Scenario |
|-------------|-----------|----------|
| 409 Conflict | `RoomNotEmptyException` | Deleting a room that still has sensors |
| 422 Unprocessable Entity | `LinkedResourceNotFoundException` | Creating a sensor with a non-existent roomId |
| 403 Forbidden | `SensorUnavailableException` | Posting a reading to a sensor in MAINTENANCE status |
| 500 Internal Server Error | `GenericExceptionMapper` | Any unhandled runtime exception |

## Prerequisites

- **Java 17** or higher
- **Apache Maven 3.8+**

## Build & Run

```bash
# Clone the repository
git clone <repo-url>
cd <repo-folder>

# Build the project
mvn clean package

# Run the server
java -jar target/smartcampus-api-1.0-SNAPSHOT.jar
```

The server starts at `http://localhost:8080/api/v1`.

## Sample curl Commands

### 1. API Discovery

```bash
curl -s http://localhost:8080/api/v1
```

Response:
```json
{
  "name": "Smart Campus Sensor & Room Management API",
  "version": "1.0",
  "description": "RESTful API for managing campus rooms, sensors, and sensor readings.",
  "contact": {
    "name": "Smart Campus Dev Team",
    "email": "admin@smartcampus.ac.uk"
  },
  "resources": {
    "rooms": "/api/v1/rooms",
    "sensors": "/api/v1/sensors"
  }
}
```

### 2. Create a Room

```bash
curl -s -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"LIB-301","name":"Library Quiet Study","capacity":50}'
```

Response (201 Created):
```json
{
  "id": "LIB-301",
  "name": "Library Quiet Study",
  "capacity": 50,
  "sensorIds": []
}
```

### 3. Register a Sensor in a Room

```bash
curl -s -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"TEMP-001","type":"Temperature","status":"ACTIVE","currentValue":0.0,"roomId":"LIB-301"}'
```

Response (201 Created):
```json
{
  "id": "TEMP-001",
  "type": "Temperature",
  "status": "ACTIVE",
  "currentValue": 0.0,
  "roomId": "LIB-301"
}
```

### 4. Post a Sensor Reading (updates currentValue)

```bash
curl -s -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":22.5}'
```

Response (201 Created):
```json
{
  "id": "a1b2c3d4-uuid-here",
  "timestamp": 1712500000000,
  "value": 22.5
}
```

### 5. Attempt to Delete a Room with Sensors (409 Conflict)

```bash
curl -s -X DELETE http://localhost:8080/api/v1/rooms/LIB-301
```

Response (409 Conflict):
```json
{
  "error": "Resource Conflict",
  "status": 409,
  "message": "Cannot delete room 'LIB-301' because it still has active sensors assigned to it. Remove or reassign all sensors before decommissioning this room."
}
```

### Additional Examples

```bash
# Get all rooms
curl -s http://localhost:8080/api/v1/rooms

# Get a specific room
curl -s http://localhost:8080/api/v1/rooms/LIB-301

# Get all sensors
curl -s http://localhost:8080/api/v1/sensors

# Filter sensors by type
curl -s "http://localhost:8080/api/v1/sensors?type=Temperature"

# Get reading history for a sensor
curl -s http://localhost:8080/api/v1/sensors/TEMP-001/readings

# Delete a room (only succeeds if no sensors assigned)
curl -s -X DELETE http://localhost:8080/api/v1/rooms/LIB-301
```

## Project Structure

```
src/main/java/com/smartcampus/
├── Main.java                          # Grizzly server entry point
├── SmartCampusApplication.java        # JAX-RS Application subclass
├── model/
│   ├── Room.java                      # Room POJO
│   ├── Sensor.java                    # Sensor POJO
│   └── SensorReading.java            # SensorReading POJO
├── repository/
│   ├── RoomRepository.java           # In-memory room store
│   ├── SensorRepository.java         # In-memory sensor store
│   └── SensorReadingRepository.java  # In-memory reading store
├── resource/
│   ├── DiscoveryResource.java        # GET /api/v1
│   ├── SensorRoom.java              # /api/v1/rooms
│   ├── SensorResource.java          # /api/v1/sensors
│   └── SensorReadingResource.java   # /api/v1/sensors/{id}/readings (sub-resource)
└── exception/
    ├── RoomNotEmptyException.java              # 409 Conflict
    ├── RoomNotEmptyExceptionMapper.java
    ├── LinkedResourceNotFoundException.java    # 422 Unprocessable Entity
    ├── LinkedResourceNotFoundExceptionMapper.java
    ├── SensorUnavailableException.java         # 403 Forbidden
    ├── SensorUnavailableExceptionMapper.java
    └── GenericExceptionMapper.java             # 500 catch-all
```

## Technology Stack

- **Java 17**
- **Jersey 3.1.5** (JAX-RS reference implementation)
- **Grizzly HTTP Server** (embedded, lightweight)
- **Jackson** (JSON serialisation/deserialisation)
- **Maven** (build tool)
