# Road Routing API

A Spring Boot REST API for managing road networks and finding the fastest routes between cities using Dijkstra's shortest path algorithm.

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Database Configuration](#database-configuration)
- [API Endpoints](#api-endpoints)
- [Database Schema](#database-schema)
- [Algorithm](#algorithm)
- [Testing](#testing)
- [Error Handling](#error-handling)

## Features

- ✅ Create and manage road networks between cities
- ✅ Automatically create cities when defining roads
- ✅ Find the fastest route between two cities using Dijkstra's algorithm
- ✅ Case-insensitive city name matching
- ✅ Comprehensive error handling with custom exceptions
- ✅ Full test coverage (unit and integration tests)

## Technology Stack

- **Java 17+**
- **Spring Boot 3.x**
- **Spring Data JPA**
- **MySQL 8.0** (production database via Docker)
- **H2 Database** (in-memory database for testing)
- **Docker & Docker Compose** (for database containerization)
- **Lombok** (for reducing boilerplate code)
- **JUnit 5** (for testing)
- **Mockito** (for mocking in unit tests)
- **Maven** (for dependency management)

## Project Structure

```
src/
├── main/
│   └── java/com/example/internship_project/
│       ├── controllers/
│       │   ├── RoadController.java          # REST endpoints for road management
│       │   ├── RouteController.java         # REST endpoints for route finding
│       │   └── GlobalExceptionHandler.java  # Centralized exception handling
│       ├── model/
│       │   ├── entity/
│       │   │   ├── City.java                # City entity
│       │   │   └── Road.java                # Road entity
│       │   ├── request/
│       │   │   ├── RoadRequest.java         # Request DTO for creating roads
│       │   │   └── RouteRequest.java        # Request DTO for route finding
│       │   ├── response/
│       │   │   ├── RoadResponse.java        # Response DTO for road operations
│       │   │   └── RouteResponse.java       # Response DTO for route results
│       │   ├── exceptions/
│       │   │   ├── CityNotFound.java        # Exception for missing cities
│       │   │   └── NoRouteFound.java        # Exception for unreachable destinations
│       │   └── RoadInfo.java                # DTO for road information
│       ├── repositories/
│       │   ├── CityRepository.java          # JPA repository for cities
│       │   └── RoadRepository.java          # JPA repository for roads
│       └── services/
│           ├── RoadService.java             # Business logic for road management
│           └── RouteService.java            # Dijkstra's algorithm implementation
└── test/
    └── java/com/example/internship_project/
        ├── controllers/
        │   ├── RoadControllerTest.java      # Integration tests for road endpoints
        │   └── RouteControllerTest.java     # Integration tests for route endpoints
        └── services/
            ├── RoadServiceTest.java         # Unit tests for road service
            └── RouteServiceTest.java        # Unit tests for route service
```

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose (for running MySQL database)

### Installation & Setup

1. Clone the repository:
```bash
git clone <repository-url>
cd internship_project
```

2. Start the MySQL database:
```bash
docker compose up -d mysql
```

3. Verify the database is running:
```bash
docker ps
```

You should see the `internship-mysql` container running.

### Running the Application

#### Option 1: Run with Maven (Development)
```bash
mvn spring-boot:run
```

#### Option 2: Build and Run JAR (Production)

1. Build the project and create the JAR file:
```bash
mvn clean package
```

This will create a JAR file in the `target/` directory.

2. Run the JAR file:
```bash
java -jar target/internship_project-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

### Stopping the Application

- If running with Maven: Press `Ctrl+C`
- If running the JAR: Press `Ctrl+C`
- To stop the database:
```bash
docker compose down
```

### Running Tests

Start the MySQL database:
```bash
docker compose up -d mysql
```

Run all tests:
```bash
mvn test
```

Run specific test class:
```bash
mvn test -Dtest=RouteServiceTest
```

Run controller tests only:
```bash
mvn test -Dtest=RoadControllerTest,RouteControllerTest
```

Run service tests only:
```bash
mvn test -Dtest=RoadServiceTest,RouteServiceTest
```

## API Endpoints

### 1. Create Roads

**Endpoint:** `POST /roads`

**Description:** Creates one or more roads between cities. Cities are automatically created if they don't exist.

**Request Body:**
```json
{
  "roadsDetails": [
    {
      "fromCity": "Jakarta",
      "toCity": "Bandung",
      "travelTimeMinutes": 180
    },
    {
      "fromCity": "Bandung",
      "toCity": "Semarang",
      "travelTimeMinutes": 240
    }
  ]
}
```

**Success Response:**
- **Status:** 201 Created
```json
{
  "listOfRoads": [
    {
      "id": "uuid",
      "fromCity": {
        "id": "uuid",
        "name": "Jakarta"
      },
      "toCity": {
        "id": "uuid",
        "name": "Bandung"
      },
      "travelTime": 180
    }
  ]
}
```

**Error Responses:**
- **Status:** 400 Bad Request (if travel time is negative)
```json
{
  "error": "Travel time cannot be negative"
}
```
- **Status:** 400 Bad Request (if road list is empty)
```json
{
  "error": "the request can not be empty"
}
```

### 2. Find Fastest Route

**Endpoint:** `POST /routes/fastest`

**Description:** Finds the fastest route between two cities using Dijkstra's algorithm.

**Request Body:**
```json
{
  "sourceCity": "Jakarta",
  "destinationCity": "Surabaya"
}
```

**Success Response:**
- **Status:** 200 OK
```json
{
  "pathCities": ["Jakarta", "Semarang", "Surabaya"],
  "pathRoads": [
    {
      "fromCity": "Jakarta",
      "toCity": "Semarang",
      "travelTimeMinutes": 300
    },
    {
      "fromCity": "Semarang",
      "toCity": "Surabaya",
      "travelTimeMinutes": 210
    }
  ],
  "totalTravelTimeMinutes": 510
}
```

**Error Responses:**
- **Status:** 404 Not Found (if city doesn't exist)
```json
{
  "error": "City not found: NonExistentCity"
}
```

- **Status:** 404 Not Found (if no route exists)
```json
{
  "error": "No route found from Jakarta to Surabaya"
}
```

**Special Cases:**
- If source and destination are the same city:
```json
{
  "pathCities": ["Jakarta"],
  "pathRoads": [],
  "totalTravelTimeMinutes": 0
}
```

## Database Schema

### Cities Table
```sql
CREATE TABLE cities (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);
```

### Roads Table
```sql
CREATE TABLE roads (
    id UUID PRIMARY KEY,
    from_city_id UUID NOT NULL,
    to_city_id UUID NOT NULL,
    travel_time BIGINT NOT NULL,
    FOREIGN KEY (from_city_id) REFERENCES cities(id),
    FOREIGN KEY (to_city_id) REFERENCES cities(id)
);
```

## Algorithm

The application uses **Dijkstra's shortest path algorithm** to find the fastest route between cities:

1. **Graph Construction:** Roads are represented as a directed graph where cities are nodes and roads are weighted edges
2. **Priority Queue:** Uses a min-heap to always process the city with the shortest known distance
3. **Distance Tracking:** Maintains the shortest distance to each city from the source
4. **Path Reconstruction:** Traces back through the optimal path using a predecessor map

**Time Complexity:** O((V + E) log V) where V is the number of cities and E is the number of roads

**Space Complexity:** O(V + E) for storing the graph and tracking distances

### Key Features:
- Handles disconnected graphs (throws `NoRouteFound` exception)
- Supports same source and destination (returns 0 travel time)
- Case-insensitive city name matching
- Efficient pathfinding for large road networks

## Testing

### Test Structure

The project includes comprehensive test coverage organized into two main categories:

#### 1. Integration Tests (Controller Layer)
Located in `src/test/java/com/example/internship_project/controllers/`

**RoadControllerTest.java** - Tests road creation endpoints with real database:
- Creating single roads
- Creating multiple roads
- Empty request validation
- Negative travel time validation
- Full request-response cycle validation

**RouteControllerTest.java** - Tests route finding endpoints with real database:
- Finding multi-hop routes
- Finding direct routes
- City not found scenarios
- No route available scenarios
- Same source and destination handling
- Missing request body validation

#### 2. Unit Tests (Service Layer)
Located in `src/test/java/com/example/internship_project/services/`

**RoadServiceTest.java** - Tests road service business logic with mocked dependencies:
- Creating roads with existing cities
- Creating roads with new cities (auto-creation)
- Creating multiple roads
- Empty request exception handling
- Negative travel time validation
- Zero travel time handling
- Case-insensitive city name matching

**RouteServiceTest.java** - Tests route finding algorithm with mocked dependencies:
- Direct route calculation
- Multi-hop route calculation
- No route available scenarios
- Source city not found exception
- Destination city not found exception
- Same source and destination handling
- Case-insensitive city matching
- Path correctness verification

### Test Scenarios Covered:
- ✅ Creating single and multiple roads
- ✅ Automatic city creation when roads are defined
- ✅ Empty request validation (throws `IllegalArgumentException`)
- ✅ Negative travel time validation
- ✅ Zero travel time acceptance
- ✅ Finding direct and multi-hop routes
- ✅ City not found scenarios
- ✅ No route available scenarios
- ✅ Same source and destination
- ✅ Case-insensitive city matching
- ✅ Complex routing scenarios with multiple paths
- ✅ Path correctness and total time calculation

### Running Test Suites:

```bash
# All tests
mvn test

# Integration tests only
mvn test -Dtest=RoadControllerTest,RouteControllerTest

# Service unit tests only
mvn test -Dtest=RoadServiceTest,RouteServiceTest

# Specific test class
mvn test -Dtest=RoadServiceTest

# Specific test method
mvn test -Dtest=RoadServiceTest#testCreateRoadsEmptyList
```

### Test Annotations Used:
- `@SpringBootTest` - Full application context for integration tests
- `@AutoConfigureMockMvc` - Auto-configures MockMvc for controller testing
- `@Transactional` - Rolls back database changes after each test
- `@ExtendWith(MockitoExtension.class)` - Enables Mockito for unit tests
- `@Mock` - Creates mock objects
- `@InjectMocks` - Injects mocks into the tested class

## Error Handling

The application uses a centralized exception handler (`GlobalExceptionHandler.java`) that catches and formats exceptions:

| Exception | HTTP Status | Description |
|-----------|-------------|-------------|
| `CityNotFound` | 404 Not Found | Requested city doesn't exist in database |
| `NoRouteFound` | 404 Not Found | No path exists between source and destination |
| `IllegalArgumentException` | 400 Bad Request | Invalid input (e.g., negative travel time or empty request) |

## Example Usage

### Creating a Road Network

```bash
curl -X POST http://localhost:8080/roads \
  -H "Content-Type: application/json" \
  -d '{
    "roadsDetails": [
      {"fromCity": "Jakarta", "toCity": "Bandung", "travelTimeMinutes": 180},
      {"fromCity": "Bandung", "toCity": "Semarang", "travelTimeMinutes": 240},
      {"fromCity": "Semarang", "toCity": "Surabaya", "travelTimeMinutes": 210},
      {"fromCity": "Jakarta", "toCity": "Semarang", "travelTimeMinutes": 300}
    ]
  }'
```

### Finding the Fastest Route

```bash
curl -X POST http://localhost:8080/routes/fastest \
  -H "Content-Type: application/json" \
  -d '{
    "sourceCity": "Jakarta",
    "destinationCity": "Surabaya"
  }'
```

**Response:**
```json
{
  "pathCities": ["Jakarta", "Semarang", "Surabaya"],
  "pathRoads": [
    {
      "fromCity": "Jakarta",
      "toCity": "Semarang",
      "travelTimeMinutes": 300
    },
    {
      "fromCity": "Semarang",
      "toCity": "Surabaya",
      "travelTimeMinutes": 210
    }
  ],
  "totalTravelTimeMinutes": 510
}
```

## Design Decisions

1. **Unidirectional Roads:** Roads are one-way by default. For bidirectional roads, create two separate road entries.

2. **Automatic City Creation:** Cities are created automatically when defining roads to simplify the API.

3. **Case-Insensitive Matching:** City names are matched case-insensitively for better user experience.

4. **UUID Primary Keys:** Using UUIDs instead of auto-increment for better distributed system support.

5. **Lazy Loading:** City relationships in Road entity use lazy loading to optimize performance.

6. **Empty Request Validation:** The API validates that road creation requests contain at least one road, throwing an `IllegalArgumentException` with the message "the request can not be empty" if the list is empty.
