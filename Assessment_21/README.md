# Day 21 – Healthcare Reporting (Set 3)

## Project assumptions
This package is a deployment template for an existing Spring Boot Java service. It expects:
- Java 21 and Maven
- `pom.xml` and `src/` in the project root
- a runnable Spring Boot JAR produced under `target/`
- MySQL Connector/J in the Maven dependencies
- the service listens on port 8080

The Dockerfile and Compose file are ready to place in the root of that existing Java project. This package does not invent the healthcare business logic or a runnable application JAR.

## Files
- `Day21_Set3_Report.docx`: complete assessment report and architecture diagram
- `Dockerfile`: multi-stage Java build; runtime uses a non-root account
- `docker-compose.yml`: application + MySQL 8.4 with health check and persistent volume
- `application.properties`: Spring Boot datasource environment-variable configuration
- `.env.example`: template for local secrets; copy to `.env` and set private values
- `evidence/`: instructions for capturing real execution evidence

## Run locally
1. Copy these deployment files into the root of your existing Spring Boot Maven project.
2. Ensure `pom.xml` contains the MySQL Connector/J dependency and that the application uses Spring datasource configuration.
3. Copy `.env.example` to `.env`, then replace both placeholder values with local-only passwords. Do not commit `.env`.
4. Build and start:
   ```bash
   docker compose up --build -d
   ```
5. Check status:
   ```bash
   docker compose ps
   ```
6. Inspect application logs:
   ```bash
   docker compose logs --tail=100 application
   ```
7. Verify MySQL login:
   ```bash
   docker compose exec database sh -c 'mysql -uhealthcare -p"$MYSQL_PASSWORD" healthcare_db -e "SELECT 1;"'
   ```
8. Stop containers but preserve the database volume:
   ```bash
   docker compose down
   ```

## Important
A real successful build and database connection cannot be claimed until these commands are run against the actual Java application. Capture terminal screenshots and save them in `evidence/`. The report identifies these as evidence to be collected rather than fabricated results.

For production, do not use `.env` as the long-term secret store. Use AWS Secrets Manager or Parameter Store, private subnets/security groups, TLS, encryption at rest, least-privilege IAM, backups, and audit logging. Restrict public access to the database; the Compose port mapping is for local development only.
