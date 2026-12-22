# Telehealth Appointment and e-Prescription Platform

## Overview
This is a complete Java 21, JDBC, and MySQL 8+ console application for telehealth patient registration, doctor scheduling, consultations, e-prescriptions, invoices, payments, medical history, availability, and analytics.

## Technology
- Java JDK 21
- Maven
- MySQL 8+
- MySQL Connector/J 9.4.0
- JDBC with PreparedStatement
- JUnit 5
- VS Code

## Architecture
The application uses entity, DAO, JDBC implementation, service, validation, exception, utility, and console main packages.

- Entities contain no database logic.
- DAO interfaces isolate SQL access.
- JDBC implementations contain PreparedStatement queries matching `database/Telehealth_Full_Database_Setup_FIXED.sql`.
- Services enforce business rules and manage transaction boundaries.
- `DBConnection` loads credentials from external `db.properties`; no password is stored in source.

## Setup
1. Install JDK 21 and MySQL 8+.
2. Run `database/Telehealth_Full_Database_Setup_FIXED.sql` to create and seed `telehealth_db`.
3. Copy `db.properties.example` to `db.properties`.
4. Set `db.username` and `db.password` in `db.properties`.
5. Run `mvn clean package`.
6. Run `java -cp target/classes;target/dependency/* com.telehealth.main.AppMain` from PowerShell, or add the connector to the classpath.

No SQL password should be committed.

## Database relationships
Patients have allergies and appointments. Doctors have specialities through `doctor_specialities`. Appointments can have a prescription and one invoice. Prescriptions have medicines through `prescription_medicines`. Payments belong to invoices. Doctor availability is stored independently.

## Business rules
- BOOKED appointments require no doctor overlap.
- Appointment rescheduling excludes the current appointment and preserves the 30-minute duration.
- Consultations can only complete BOOKED appointments.
- Allergy checks compare medicine names with recorded allergen text. This is name-based and is not a complete clinical safety mapping because the schema has no active ingredient or allergen-drug relationship.
- Cancellations less than two hours before start add ₹200; later cancellations add ₹0.
- A follow-up is valid only for the same patient and doctor, references a COMPLETED original, and starts no more than seven days after it.
- Follow-up invoices have a zero consultation fee.
- Payments cannot exceed the invoice balance.

## Concurrency
Appointment booking locks the doctor row and the database query locks out overlapping insert work as far as the database transaction and isolation level allow. Application-level overlap checks remain subject to MySQL isolation behavior and schema constraints. Cancellation, payment, and consultation operations use transactions and rollback on failures.

## Revenue report limitation
The `vw_revenue_per_speciality` view attributes each doctor's revenue once to the lowest-ID linked speciality. Doctors with multiple specialities are therefore not double-counted, but revenue is not uniquely or clinically assigned across all specialities.

## Running tests
Unit tests use test doubles and do not require a personal database:
`mvn test`

Integration tests can be separated by connecting to `telehealth_db` using `db.properties`.

## Console menu
The main menu provides patient, doctor, appointment, consultation, prescription, history, invoice, payment, report, and availability sections. Menu choices and date, decimal, integer, phone, email, and required text inputs are validated.

## Known limitations
- Allergy matching is a text-name approximation.
- Revenue attribution follows the existing view.
- Application lock coverage cannot replace a database-level advisory locking or exclusion mechanism for every deployment.
- Normal unit tests do not require live MySQL.

## AI usage disclosure
This project was generated and reviewed with AI assistance for boilerplate, architecture, validation, and documentation. Database compatibility was checked against the supplied SQL setup file.

## Demonstration checklist
1. Initialize MySQL and configure `db.properties`.
2. Register a patient and doctor.
3. List specialities and link a doctor.
4. Book and reschedule an appointment.
5. Add an appointment without overlap.
6. Complete a consultation and add medicines.
7. Review a patient history.
8. Record partial and final payments.
9. Cancel a late appointment and verify ₹200.
10. Run all reports.
