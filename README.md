# Airport Information API

A Spring Boot WebFlux microservice that provides airport information by ICAO codes. Built with reactive programming principles and resilience patterns for high performance and reliability.

## Features

- **Reactive Architecture**: Built with Spring WebFlux for non-blocking, asynchronous operations
- **Resilience Patterns**: Circuit breaker, retry, timeout patterns using Resilience4j
- **Intelligent Caching**: In-memory caching with Caffeine for optimal performance
- **Validation**: Request parameter validation with detailed error responses
- **Monitoring**: Health checks and metrics via Spring Boot Actuator
- **Error Handling**: RFC 7807 Problem Details for standardized error responses

## Prerequisites

- **Java 21** or higher
- **Maven 3.9+** for dependency management
- **Git** for version control

## Setup and Run Instructions

### 1. Clone the Repository

```bash
git clone https://github.com/henriqsg/airport-info-api.git
cd airport-info-api
```

### 2. Build the Application

```bash
mvn clean compile
```

### 3. Run the Application

#### Option A: Using Maven Spring Boot Plugin
```bash
mvn spring-boot:run
```

#### Option B: Using Java JAR
```bash
mvn clean package
java -jar target/airport-info-api-1.0.0.jar
```

### 4. Verify the Application

Once started, the application will be available at:

- **API Endpoint**: `http://localhost:8080/api/v1/airports`
- **Health Check**: `http://localhost:9090/actuator/health`
- **Metrics**: `http://localhost:9090/actuator/metrics`

#### Example API Call
```bash
curl "http://localhost:8080/api/v1/airports?icao=JFK,LAX,ORD"
```

Expected response:
```json
{
  "JFK": [
    {
      "icaoIdent": "KJFK",
      "facilityName": "John F Kennedy Intl",
      "city": "New York",
      "state": "NY"
    }
  ],
  "LAX": [...],
  "ORD": [...]
}
```

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Categories

#### Unit Tests Only
```bash
mvn test -Dtest="*Test"
```

#### Integration Tests Only
```bash
mvn test -Dtest="*IntegrationTest"
```

## API Documentation

### Endpoints

#### GET /api/v1/airports
Retrieve airport information by ICAO codes.

**Parameters:**
- `icao` (required): Set of ICAO airport codes (3-4 uppercase letters)
  - Example: `?icao=JFK,LAX,ORD`
  - Validation: Must match pattern `[A-Z]{3,4}`

**Response:**
- `200 OK`: Map of ICAO codes to airport details
- `400 Bad Request`: Invalid ICAO code format
- `503 Service Unavailable`: External service unavailable

**Example:**
```bash
curl "http://localhost:8080/api/v1/airports?icao=JFK"
```

### Error Responses

All errors follow RFC 7807 Problem Details format:

```json
{
  "type": "https://henriqsg.com/problems/validation-error",
  "title": "Validation Failed",
  "status": 400,
  "detail": "One or more request parameters failed validation",
  "timestamp": "2024-01-15T10:30:00Z",
  "path": "/api/v1/airports"
}
```

## Architecture

### Core Design Principles

**Scalability:**
- Clean service layering: AirportController → DefaultAirportQueryService → AviationProvider (no business logic between layers)
- Stateless design: Each request is independent, no user sessions or request state stored in memory
- Reactive WebFlux: Handles high load of concurrent requests without blocking threads (vs traditional servlet model)
- In-memory cache limitation: Multiple instances won't share Caffeine cache data (would need Redis for true horizontal scaling)

**Resilience:**
- Circuit breaker: After 50% failure rate in 50 calls, stops calling external API for 5 seconds
- Retry logic: Retries failed calls 3 times with 200ms delay (e.g., network timeouts)
- Timeout protection: Kills requests after 2 seconds to prevent hanging
- Fallback strategy: Returns stale cache data when external API fails (e.g., 10-minute old airport data)

**Extensibility:**
- Port/Adapter pattern: AirportProvider interface can have multiple implementations
- Configuration switching: Change providers.aviation.base-url to switch to different aviation API vendors
- No tight coupling: Domain models (Airport) are independent of external API models (AviationAirportDetail)

**Observability:**
- Strategic logging: Key flow points tracked - request entry, cache hits/misses, external API calls, fallback usage
- Transparent errors: Returns structured Problem Details like {"status": 400, "title": "Validation Failed"} instead of generic error pages
- Metrics readiness: Exposes circuit breaker state, retry counts, cache hit ratios via /actuator/metrics/resilience4j.circuitbreaker.calls

### Generative AI

The Claude-4-Sonnet AI agent was used as a support tool during the development of this API. The primary focus was on implementing unit tests, integration tests, and performing general code refactoring. Additionally, it facilitated high-level discussions about best practices, identification of potential improvements, possible errors, and edge case scenarios.

### Key Components

- **Input Ports**: `AirportQueryService` - defines use cases
- **Output Ports**: `AirportProvider` - abstracts external dependencies  
- **Adapters**: 
  - `AirportController` - REST API adapter
  - `AviationProvider` - External service adapter
- **Domain**: `Airport` - Core business model

### Technology Stack

- **Framework**: Spring Boot 3.5.5 with WebFlux
- **Reactive**: Project Reactor for non-blocking operations
- **Resilience**: Resilience4j for fault tolerance
- **Caching**: Caffeine for high-performance in-memory cache
- **Validation**: Jakarta Bean Validation
- **Testing**: JUnit 5, Mockito, WireMock, Reactor Test
- **Build**: Maven 3.9+
- **Java**: Version 21

## Monitoring

### Health Checks
```bash
curl http://localhost:9090/actuator/health
```

### Metrics
```bash
# list all metric names
curl http://localhost:9090/actuator/metrics
# circuit breaker state for "aviation"
curl "http://localhost:9090/actuator/metrics/resilience4j.circuitbreaker.state?tag=name:aviation"
# count of failed calls recorded by the CB
curl "http://localhost:9090/actuator/metrics/resilience4j.circuitbreaker.calls?tag=name:aviation&tag=kind:failed"
# short-circuited calls (OPEN)
curl "http://localhost:9090/actuator/metrics/resilience4j.circuitbreaker.not.permitted.calls?tag=name:aviation"
# retries that eventually succeeded
curl "http://localhost:9090/actuator/metrics/resilience4j.retry.calls?tag=name:aviation&tag=kind:successful_with_retry"
# timeouts seen by the TimeLimiter
curl "http://localhost:9090/actuator/metrics/resilience4j.timelimiter.calls?tag=name:aviation&tag=kind:timeout"
```