
# WattWise Lite — Technical Design Document

## 1. Document Information

- Project: WattWise Lite
- Target version: 1.0
- Author: Fernando
- Document version: 1.0
- Status: Initial design baseline

## 2. Design Overview

WattWise Lite Version 1.0 is a Java console application
designed using object-oriented programming principles
and a layered application architecture.

The design separates user interaction, domain models,
business logic and data storage to improve maintainability,
testability and future extensibility.

## 3. Technology Stack

- Java 21 target
- Eclipse Temurin JDK 25 development environment
- Apache Maven
- IntelliJ IDEA
- Git
- GitHub

Version 1.0 uses Java collections for temporary storage.

## 4. Design Principles

- Encapsulation
- Abstraction
- Separation of concerns
- Single responsibility principle
- Modularity
- Reusability
- Data integrity
- Defensive programming

## 5. Application Architecture

The application follows a lightweight layered architecture.

### Presentation Layer

Responsible for:

- Displaying console menus.
- Accepting user input.
- Displaying calculation results.
- Communicating validation errors.

### Service Layer

Responsible for:

- Managing electricity purchases.
- Managing meter readings.
- Enforcing business rules.
- Performing electricity consumption calculations.
- Calculating expenditure and estimated days remaining.

### Repository Layer

Responsible for:

- Storing records in memory.
- Retrieving records.
- Updating records.
- Deleting purchase records.

### Domain Model

Responsible for representing electricity purchases
and electricity meter readings.

## 6. Planned Package Structure

    za.co.wattwise
    ├── Main.java
    ├── model
    │   ├── ElectricityPurchase.java
    │   └── MeterReading.java
    ├── repository
    │   ├── PurchaseRepository.java
    │   └── MeterReadingRepository.java
    ├── service
    │   ├── PurchaseService.java
    │   ├── MeterReadingService.java
    │   └── ElectricityAnalyticsService.java
    └── ui
        └── ConsoleMenu.java

This structure may evolve during implementation.

## 7. Domain Models

### 7.1 ElectricityPurchase

Represents an individual prepaid electricity purchase.

| Attribute | Data Type | Description |
|-----------|-----------|-------------|
| id | long | Unique purchase identifier |
| purchaseDateTime | LocalDateTime | Date and time of purchase |
| amountPaid | BigDecimal | Amount paid in ZAR |
| unitsPurchased | BigDecimal | Electricity purchased in kWh |

Responsibilities:

- Represent valid electricity purchase information.
- Protect internal object state.
- Calculate the effective cost per kWh.

### 7.2 MeterReading

Represents the remaining prepaid electricity balance
recorded at a particular date and time.

| Attribute | Data Type | Description |
|-----------|-----------|-------------|
| id | long | Unique reading identifier |
| readingDateTime | LocalDateTime | Date and time of reading |
| remainingKwh | BigDecimal | Remaining electricity balance |

Responsibilities:

- Represent valid meter balance information.
- Protect internal object state.
- Provide reading information for consumption analysis.

## 8. Data Type Decisions

### BigDecimal

Used for monetary amounts and electricity quantities
to avoid binary floating-point representation errors.

### LocalDateTime

Used for purchase and meter reading timestamps.

Time information is required to calculate elapsed
consumption periods and identify relevant top-ups.

Version 1.0 assumes South African local time.

### long

Used for unique record identifiers.

Identifiers remain stable when records are edited
and are not reused after deletion within a session.

### ArrayList

Used for temporary in-memory record storage.

Records are lost when the application terminates.

## 9. Class Responsibilities

| Class | Responsibility |
|-------|----------------|
| Main | Application entry point and component initialisation |
| ConsoleMenu | User interaction and console navigation |
| ElectricityPurchase | Purchase domain model |
| MeterReading | Meter reading domain model |
| PurchaseRepository | In-memory purchase storage |
| MeterReadingRepository | In-memory meter reading storage |
| PurchaseService | Purchase management and validation |
| MeterReadingService | Meter reading management and validation |
| ElectricityAnalyticsService | Expense and consumption calculations |

## 10. UML Class Diagram

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }

    class ConsoleMenu {
        +start() void
    }

    class ElectricityPurchase {
        -long id
        -LocalDateTime purchaseDateTime
        -BigDecimal amountPaid
        -BigDecimal unitsPurchased
        +calculateCostPerKwh() BigDecimal
    }

    class MeterReading {
        -long id
        -LocalDateTime readingDateTime
        -BigDecimal remainingKwh
    }

    class PurchaseRepository {
        -List~ElectricityPurchase~ purchases
    }

    class MeterReadingRepository {
        -List~MeterReading~ readings
    }

    class PurchaseService
    class MeterReadingService
    class ElectricityAnalyticsService

    Main --> ConsoleMenu
    ConsoleMenu --> PurchaseService
    ConsoleMenu --> MeterReadingService
    ConsoleMenu --> ElectricityAnalyticsService

    PurchaseService --> PurchaseRepository
    MeterReadingService --> MeterReadingRepository

    ElectricityAnalyticsService --> PurchaseRepository
    ElectricityAnalyticsService --> MeterReadingRepository

    PurchaseRepository --> "0..*" ElectricityPurchase
    MeterReadingRepository --> "0..*" MeterReading
```

The diagram represents the initial planned design.
Additional constructors and methods will be introduced
during implementation.

## 11. Business Logic

### 11.1 Effective Cost per kWh

    Cost per kWh = Amount paid / Units purchased

### 11.2 Monthly Expenditure

    Monthly expenditure = Sum of purchase amounts
                          within the selected month

The selected month must include both month and year.

### 11.3 Electricity Consumption

    Consumption = Starting meter balance
                  + Units added during the period
                  - Ending meter balance

Only purchases occurring after the starting reading
and up to and including the ending reading are counted.

This assumes purchases are loaded immediately and
readings include top-ups recorded at the same timestamp.

### 11.4 Average Daily Consumption

    Average daily consumption = Total consumption
                                / Elapsed days

Elapsed days are calculated using the actual elapsed
time between meter readings, including partial days.

### 11.5 Estimated Days Remaining

    Estimated days remaining = Latest meter balance
                               / Average daily consumption

The initial estimation uses the consumption rate
between the earliest and latest recorded meter readings.

The estimate is unavailable when there is insufficient
data or the average consumption rate is zero.

The estimate represents the remaining duration as of
the latest meter reading.

## 12. Validation Rules

- Purchase amounts must be greater than zero.
- Purchased units must be greater than zero.
- Remaining meter balances cannot be negative.
- Record identifiers must be unique.
- Required timestamps cannot be null.
- Duplicate meter reading timestamps are rejected.
- Consumption periods must have positive elapsed time.
- Calculated consumption cannot be negative.
- Division by zero must be prevented.
- Invalid user input must produce meaningful feedback.
- Invalid edits must not modify existing valid records.

## 13. Calculation Precision

- Monetary input supports up to two decimal places.
- Electricity quantities support up to three decimal places.
- Inputs exceeding the supported precision are rejected.
- Intermediate calculations retain additional precision.
- Division uses an explicit rounding policy.
- Displayed calculation results use two decimal places.
- RoundingMode.HALF_UP is used for displayed results.

Derived values are calculated when required rather than
stored as independent records.

## 14. Console Menu Design

    ========================================
                 WATTWISE LITE
                  Version 1.0
    ========================================

    1. Record electricity purchase
    2. View electricity purchases
    3. Edit electricity purchase
    4. Delete electricity purchase
    5. Record meter reading
    6. Calculate effective cost per kWh
    7. View monthly expenditure
    8. View average daily consumption
    9. Estimate days remaining
    0. Exit

    Enter your choice:

## 15. Error Handling Strategy

The application validates user input before creating
or modifying records.

Invalid input must not terminate the application
unexpectedly.

The console interface displays appropriate messages
and allows the user to retry.

Domain objects and services enforce business rules
independently of the user interface.

## 16. Testing Strategy

### Version 1.0

Manual functional testing will cover:

- Valid purchase creation.
- Invalid purchase rejection.
- Purchase editing and deletion.
- Meter reading creation.
- Invalid meter balance rejection.
- Effective cost calculations.
- Monthly expenditure calculations.
- Consumption calculations.
- Insufficient data handling.
- Division by zero prevention.
- Invalid menu input.
- Successful application termination.

### Future Automated Testing

JUnit tests will verify domain models, validation
rules and business calculations.

## 17. Future Architecture Evolution

### Version 2.0

- Introduce Spring Boot.
- Replace in-memory storage with PostgreSQL.
- Introduce Spring Data JPA.
- Retain reusable business logic.
- Implement persistent data storage.

### Version 3.0

- Introduce Spring MVC controllers.
- Implement Thymeleaf templates.
- Create a Bootstrap web interface.
- Introduce historical consumption charts.
- Expand automated test coverage.
- Complete portfolio documentation.

## 18. Design Limitations

- Single-household application.
- Temporary in-memory storage.
- Manual electricity record entry.
- No direct meter communication.
- No appliance-level consumption measurement.
- Consumption estimates depend on accurate historical data.
- Purchase timestamps are assumed to represent top-up times.

## 19. Related Documentation

- [Project README](../README.md)
- [Software Requirements Specification](requirements.md)
