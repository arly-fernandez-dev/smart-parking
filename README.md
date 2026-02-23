# Smart Parking - Parking Management System

A microservice for managing employee parking with real-time availability tracking, distributed locking, and automated payment calculation.

## Features

- **Entry Registration**: Validate parking availability and register vehicle entry
- **Spot Assignment**: Track vehicle location with sensor-based spot detection
- **Exit Processing**: Calculate fees and generate parking session summary
- **Real-time Availability**: Fast availability checks using Redis cache
- **Distributed Locking**: Prevent race conditions across multiple service instances
- **Electric Charger Support**: Dedicated spots with additional charging fees

## API Endpoints

### Parking Operations

**Register Entry**
```http
POST /api/v1/parking/entry
Content-Type: application/json

{
  "licensePlate": "ABC123",
  "requiresElectricCharger": false
}
```

**Occupy Spot**
```http
POST /api/v1/parking/occupy
Content-Type: application/json

{
  "licensePlate": "ABC123",
  "spotNumber": 42
}
```

**Register Exit**
```http
POST /api/v1/parking/exit/{licensePlate}
```

### Monitoring

**Check Availability**
```http
GET /api/test/availability
```

## Technologies

- **Java 17** - Programming language
- **Spring Boot 3.5.10** - Application framework
- **Spring Data JPA** - Database access
- **H2 Database** - In-memory database
- **Liquibase** - Database migration management
- **Redis** - Distributed caching and locking
- **Redisson** - Redis client with distributed lock support
- **Lombok** - Code generation
- **Maven** - Build tool

## Architecture

**Hexagonal Architecture (Ports & Adapters)**
```
├── domain/              # Business logic
│   ├── model/          # Entities
│   ├── ports.in/       # Use cases
│   └── ports.out/      # Repository interfaces
├── application/         # Application services
└── infrastructure/      # External adapters
    ├── adapter.rest/   # REST controllers
    ├── adapter.persistence/  # JPA repositories
    └── adapter.cache/  # Redis cache
```

## Pricing

- **First 3 hours**: €2.50/hour
- **Additional hours**: €2.00/hour
- **Electric charger**: €3.50 fixed fee

## Parking Capacity

- **Total spots**: 100
- **Electric charger spots**: 20 (spots 1-20)
- **Regular spots**: 80 (spots 21-100)

## Running Locally

### Prerequisites

- Java 17+
- Maven 3.6+
- Docker

### Steps

1. **Start Redis**
```bash
docker-compose up -d
```

2. **Run Application**
```bash
mvn clean spring-boot:run
```

3. **Access Application**
- API: http://localhost:8080
- H2 Console: http://localhost:8080/h2-console

### Test Complete Flow

```bash
# 1. Register entry
curl -X POST http://localhost:8080/api/v1/parking/entry \
  -H "Content-Type: application/json" \
  -d '{"licensePlate":"ABC123","requiresElectricCharger":false}'

# 2. Occupy spot
curl -X POST http://localhost:8080/api/v1/parking/occupy \
  -H "Content-Type: application/json" \
  -d '{"licensePlate":"ABC123","spotNumber":42}'

# 3. Register exit
curl -X POST http://localhost:8080/api/v1/parking/exit/ABC123

# 4. Check availability
curl http://localhost:8080/api/test/availability
```

## Additional Documentation

- [STARTUP_GUIDE.md](STARTUP_GUIDE.md) - Detailed setup instructions
- [REDIS_TESTING_GUIDE.md](REDIS_TESTING_GUIDE.md) - Distributed locking testing
- [NOTAS.md](NOTAS.md) - Architecture decisions
- [SmartPark_API.postman_collection.json](SmartPark_API.postman_collection.json) - Postman collection
