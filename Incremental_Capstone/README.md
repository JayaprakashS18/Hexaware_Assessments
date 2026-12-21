# TravelMate – Java + MySQL JDBC

Console-based Travel Booking System based on the Hexaware TravelMate case study.

## Technology
- Java 17+ (the case study recommends JDK 21 LTS)
- MySQL 8+
- JDBC / MySQL Connector/J
- Maven

## 1. Create the database
1. Open MySQL Workbench.
2. Open `database/TravelMateDB.sql`.
3. Execute the complete script. It creates `TravelMateDB`, six tables and 10 sample rows per table.

## 2. Configure credentials
Open `src/main/resources/db.properties` and set your MySQL username and password:
```
db.host=localhost
db.port=3306
db.name=TravelMateDB
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```

## 3. Run
From the project root:
```
mvn clean compile
mvn exec:java
```
The Maven dependency downloads MySQL Connector/J automatically. In Eclipse, import as **Existing Maven Project**, wait for dependencies to download, then run `com.travelmate.main.MainModule`.

## Implemented
- Six-table MySQL schema with primary keys, foreign keys, unique and check constraints.
- `PropertyUtil` and `DBConnection` with reconnectable JDBC connections.
- Strongly typed entity, service interface and JDBC implementation layers.
- All 30 CRUD operations through existing generic CRUD and typed service methods.
- Transactional booking reservation, cancellation, inventory restoration and exact-payment verification.
- Seven custom exceptions and domain validation.
- Six collection-based report methods.
- Four ExecutorService/CompletableFuture-compatible concurrency demonstrations.
- Package pricing: at least two components qualify for the configurable 10% default bundle discount.
- Refund policy defaults to the full booking amount unless a future configurable policy changes it.
- Mock/console notifications are used when no SMTP provider is configured.

## Database migration
Run `database/TravelMateDB.sql` first. The optional `Booking` workflow columns are appended with `ALTER TABLE`; do not run the optional migration twice on the same schema.

Do not commit a real database password to source control.
