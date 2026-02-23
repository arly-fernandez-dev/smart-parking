# SmartPark - Startup Instructions

## Prerequisites

1. **Java 17**
2. **Maven 3.6+**
3. **Docker** (for Redis)

## Quick Start

### 1. Start Redis
```bash
docker-compose up -d
```

Verify Redis is running:
```bash
docker ps | findstr redis
```

### 2. Start the Application
```bash
mvn clean spring-boot:run
```

### 3. Verify Liquibase Migrations

Check the console logs for:
```
Liquibase: Successfully acquired change log lock
Liquibase: Creating database history table with name: DATABASECHANGELOG
Liquibase: Reading from DATABASECHANGELOG
Liquibase: Running Changeset: db/changelog/v1.0/001-create-users-table.sql
Liquibase: Running Changeset: db/changelog/v1.0/002-create-parking-spots-table.sql
Liquibase: Running Changeset: db/changelog/v1.0/003-create-parking-sessions-table.sql
Liquibase: Running Changeset: db/changelog/v1.0/004-insert-initial-parking-spots.sql
Liquibase: Running Changeset: db/changelog/v1.0/005-insert-initial-users.sql
```

### 4. Access H2 Console

Open browser: http://localhost:8080/h2-console

**Connection Settings:**
- JDBC URL: `jdbc:h2:mem:smartparkdb`
- Username: `sa`
- Password: (leave empty)

### 5. Verify Master Data

Run these queries in H2 Console:

```sql
-- Check parking spots (should be 100 rows)
SELECT COUNT(*) as total_spots FROM parking_spots;

-- Check electric spots (should be 20 rows)
SELECT COUNT(*) as electric_spots FROM parking_spots WHERE has_electric_charger = TRUE;

-- Check users (should be 6 rows)
SELECT * FROM users;

-- Verify all tables exist
SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'PUBLIC';
```

Expected tables:
- `USERS`
- `PARKING_SPOTS`
- `PARKING_SESSIONS`
- `DATABASECHANGELOG` (Liquibase tracking)
- `DATABASECHANGELOGLOCK` (Liquibase locking)

### 6. Test Redis Initialization

Check logs for:
```
Redis counters initialized: total=100, electric=20
```

Test availability endpoint:
```bash
curl http://localhost:8080/api/test/availability
```

Expected response:
```json
{
  "totalAvailable": 80,
  "electricAvailable": 20,
  "hasSpots": true,
  "hasElectricSpots": true
}
```

## Test the Complete Flow

### 1. Register Entry
```bash
curl -X POST http://localhost:8080/api/v1/parking/entry \
  -H "Content-Type: application/json" \
  -d "{\"licensePlate\":\"ABC123\",\"requiresElectricCharger\":false}"
```

### 2. Occupy Spot
```bash
curl -X POST http://localhost:8080/api/v1/parking/occupy \
  -H "Content-Type: application/json" \
  -d "{\"licensePlate\":\"ABC123\",\"spotNumber\":42}"
```

### 3. Register Exit
```bash
curl -X POST http://localhost:8080/api/v1/parking/exit/ABC123
```

### 4. Check Availability (should be 100 again)
```bash
curl http://localhost:8080/api/test/availability
```

## Troubleshooting

### Liquibase Not Running
- Check `application.properties`: `spring.liquibase.enabled=true`
- Verify changelog path: `spring.liquibase.change-log=classpath:db/changelog/db.changelog-master.xml`
- Check SQL files exist in `src/main/resources/db/changelog/v1.0/`

### Redis Connection Failed
```bash
# Check Redis is running
docker ps

# Restart Redis
docker-compose restart redis

# Check Redis logs
docker logs smart-parking-redis
```

### H2 Console Not Accessible
- Verify `spring.h2.console.enabled=true` in application.properties
- Check application is running on port 8080

### No Data in Tables
- Check Liquibase logs for errors
- Verify all SQL files have correct syntax
- Check `DATABASECHANGELOG` table for executed changesets

## Master Data Summary

After successful startup, you should have:

- **100 parking spots**
  - Spots 1-20: Electric chargers
  - Spots 21-100: Regular spots
  - All initially available (is_occupied = FALSE)

- **6 users**
  - 4 with allowed occupations (MANAGER, ADMINISTRATIVE, ANALYST)
  - 2 with non-allowed occupations (PILOT, CREW) for testing

- **Redis counters**
  - Total available: 100
  - Electric available: 20

## Import Postman Collection

Import `SmartPark_API.postman_collection.json` into Postman to test all endpoints with pre-configured requests.

## Logs to Monitor

Watch for these key log messages:

1. **Liquibase execution**: `Liquibase: Running Changeset...`
2. **Redis initialization**: `Redis counters initialized: total=100, electric=20`
3. **JPA entities**: `Hibernate: create table...` (should NOT appear - DDL disabled)
4. **Application ready**: `Started SmartParkApiApplication in X seconds`