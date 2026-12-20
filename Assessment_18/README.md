# Day 18 – Set 2: Booking Service with Mockito

A self-contained Java 17 + Maven project demonstrating a booking service tested without a database or live payment provider.

## Requirements
- JDK 17+
- Maven 3.8+
- Internet access on the first build so Maven can download JUnit, Mockito and JaCoCo

## Open and run in VS Code
1. Open this folder in VS Code.
2. Install the **Extension Pack for Java** if it is not already installed.
3. Open the terminal in the project folder.
4. Run `mvn clean test` to execute the tests.
5. Run `mvn clean verify` to execute tests and enforce the 90% line-coverage threshold for `com.example.booking.service`.
6. Open `target/site/jacoco/index.html` in a browser to view the HTML coverage report.

## Requirements covered
- `BookingService` depends on `BookingDao` and `PaymentGateway`.
- `@Mock` and `@InjectMocks` isolate the service from external systems.
- `when(...).thenReturn(...)` covers successful and declined payments.
- `when(...).thenThrow(...)` covers payment and database failures.
- `verify`, `times`, `never`, `verifyNoInteractions`, and `ArgumentCaptor` verify collaboration.
- `Optional` lookup and stream-based listing are tested.
- `@CsvSource` and `@ValueSource` exercise seat availability.
- `@BeforeEach` and `@AfterEach` prepare and clean up the test fixture.
- Tests carry smoke/regression tags; one external integration test is disabled with a reason.
- JaCoCo generates a report and Maven Verify fails if the service package line coverage is below 90%.

## Coverage note
Coverage measures which lines or branches were executed by the tests. It does not prove that assertions are correct, requirements are complete, concurrency is safe, integrations work, or the application is free of defects. High coverage is useful evidence, not a correctness guarantee.

## Expected test count
There are 16 test methods including parameterized test methods. Parameterized invocations execute multiple test cases. One live integration test is intentionally disabled; the remaining unit tests use mocks only.

## Design overview
`BookingService` validates the booking, requests payment, then persists it. A declined or failed payment prevents persistence. DAO save failures are translated into a `BookingException`. The DAO's Optional and Stream methods are exposed through the service and tested independently.
