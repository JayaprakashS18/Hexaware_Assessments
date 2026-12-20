# Day 17 – Set 1: Order Service Persistence Layer

A complete Java 21 + Maven + MySQL 8.4 JDBC practice project covering every task in Set 1.

## Why Set 1?
Set 1 is the most straightforward option because it focuses on one domain (orders) and introduces JDBC, stored procedures, transactions, SQL injection prevention, records, and concurrency without the additional balance/race-condition complexity of Set 2.

## Requirements
- JDK 21 or later (virtual-thread-per-task executor requires Java 21+)
- MySQL 8.0+ (tested design targets MySQL 8.4 LTS)
- Maven 3.9+
- VS Code with Extension Pack for Java (recommended)

## 1. Create database objects
Open MySQL Workbench or the MySQL terminal and execute:

`sql/01_schema_and_data.sql`

This creates:
- `day17_order_db`
- `products` and `orders` tables
- `sp_place_order` stored procedure with two IN and two OUT parameters
- `vw_order_summary` view
- sample stock data (Monitor has only 3 units)

## 2. Configure database credentials
Set environment variables before running. Do not put passwords in source code.

Windows PowerShell:
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/day17_order_db?useSSL=false&serverTimezone=UTC"
$env:DB_USER="root"
$env:DB_PASSWORD="your_mysql_password"
```

If your MySQL password is empty, set `DB_PASSWORD` to an empty string. The default user is `root`.

## 3. Run in VS Code terminal
From the project root:
```powershell
mvn clean compile
mvn exec:java
```

## What each class demonstrates
| File | Purpose |
|---|---|
| `Db.java` | Creates a new JDBC connection on demand |
| `OrderDao.java` | Create, findById, updateStatus, delete, list using PreparedStatement and try-with-resources |
| `OrderService.java` | Calls `sp_place_order` with CallableStatement IN/OUT parameters; commits success and rolls back failure |
| `InjectionDemo.java` | Shows unsafe Statement concatenation and safe PreparedStatement parameter binding |
| `OrderSummary.java` | Java record mapped from `vw_order_summary` |
| `ConcurrentOrderDemo.java` | Runs 20 independent order tasks using a platform-thread pool and virtual-thread-per-task executor |
| `Main.java` | Runs all demonstrations |

## Task checklist
1. DAO CRUD methods: complete.
2. Stored procedure with IN/OUT parameters: complete. The procedure locks the product row with `SELECT ... FOR UPDATE`. Insufficient stock returns a status; Java explicitly calls `rollback()`.
3. SQL injection: complete. The unsafe query is intentionally vulnerable and read-only; the safe query binds the payload as a parameter.
4. View and record mapping: complete through `OrderSummary` and `listSummary()`.
5. 20 concurrent orders: complete for both executor types. Every task calls `placeOrder`, which obtains its own connection. JDBC `Connection` objects are not shared between tasks because they represent mutable transaction/session state; sharing can mix transaction boundaries and cause race conditions or driver-specific failures.

## Expected console evidence
The exact order IDs and task completion order will vary. With the initial SQL data, the important lines should resemble:

```text
1) Stored procedure success case
COMMIT: orderId=1, status=SUCCESS

2) Stored procedure rollback case (Monitor stock is only 3)
ROLLBACK: INSUFFICIENT_STOCK (no order saved; stock unchanged)

3) SQL injection demonstration
VULNERABLE Statement: returned 3 product row(s) using injected condition.
SAFE PreparedStatement: returned 0 row(s); payload treated as data.

4) DAO CRUD demonstration
Created order: Order[...]
Updated: true
All orders: [...]
View rows: [...]
Deleted: true

5) Concurrent order demonstrations
--- 20 orders using ExecutorService (platform-thread pool) ---
...
--- 20 orders using virtual-thread-per-task executor ---
...
```

This is **expected output**, not a captured run from your local MySQL server. Run the commands above to generate genuine console evidence for your submission.

## Important notes
- Run the SQL script once on a fresh database. Re-running it resets the tables and sample data.
- The 20 concurrent orders each request one Mouse. Initial Mouse stock is 40; earlier demo operations consume some stock, so some concurrent orders may eventually receive `INSUFFICIENT_STOCK` if you rerun the app repeatedly. Re-run the SQL script to reset stock before a clean demonstration.
- The vulnerable SQL is deliberately limited to a SELECT demonstration. Never use concatenated SQL with untrusted input in real applications.
- `OrderDao.create()` is a basic persistence CRUD method; business order placement should use `OrderService.placeOrder()` so stock validation and order insertion happen atomically.
- Production applications should use a connection pool such as HikariCP instead of opening a physical connection for every DAO operation. The assignment intentionally uses DriverManager to make connection ownership clear.
