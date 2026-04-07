# Smart Campus API - Agent Guide

This file mirrors CLAUDE.md. If they ever drift, prefer CLAUDE.md as the tie-breaker.

## Project

**Smart Campus Sensor & Room Management API** — a JAX-RS RESTful service.

## Tech Stack

- Java 17, Jersey 3.1.5 (JAX-RS), Grizzly HTTP Server, Jackson, Maven

## Key Constraints

- In-memory storage only (singleton repositories with `ConcurrentHashMap`)
- All responses must be JSON — never expose raw stack traces
- Resource class names must match the spec: `SensorRoom`, `SensorResource`, `SensorReadingResource`
- The API base path is `/api/v1`

## Business Logic Rules

- **Room deletion**: Block with 409 if room has active sensors
- **Sensor creation**: Verify roomId exists, else throw 422
- **Reading creation**: Reject MAINTENANCE sensors with 403
- **Reading side-effect**: Update parent sensor's `currentValue` on POST

## Build

```bash
mvn clean package
java -jar target/smartcampus-api-1.0-SNAPSHOT.jar
```

