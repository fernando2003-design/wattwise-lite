
# WattWise Lite — Software Requirements Specification

## 1. Document Information

- Project: WattWise Lite
- Target version: 1.0
- Author: Fernando
- Document version: 1.0
- Status: Initial development baseline

## 2. Problem Statement

South African households using prepaid electricity
may struggle to monitor their electricity consumption,
predict when their electricity will run out and budget
for future electricity purchases.

## 3. Project Objective

Develop an application that enables prepaid electricity
consumers to record purchases, monitor electricity
consumption, analyse expenses and estimate how long
their remaining electricity may last.

## 4. Target Users

- South African households using prepaid electricity.
- Individuals responsible for household electricity budgets.
- Consumers seeking better visibility into electricity usage.

## 5. Functional Requirements

| ID | Requirement | Priority |
|----|-------------|----------|
| FR-01 | Record electricity purchases | Must have |
| FR-02 | Record electricity meter balance readings | Must have |
| FR-03 | View historical purchase records | Must have |
| FR-04 | Edit existing purchase records | Must have |
| FR-05 | Delete existing purchase records | Must have |
| FR-06 | Calculate effective electricity cost per kWh | Must have |
| FR-07 | Calculate monthly electricity expenditure | Must have |
| FR-08 | Calculate average daily electricity consumption | Must have |
| FR-09 | Estimate the number of days of electricity remaining | Must have |
| FR-10 | Export records to CSV | Could have |

## 6. Non-Functional Requirements

| ID | Category | Requirement |
|----|----------|-------------|
| NFR-01 | Usability | Provide clear console menus and instructions. |
| NFR-02 | Reliability | Perform calculations consistently using valid data. |
| NFR-03 | Robustness | Handle invalid user input without unexpected termination. |
| NFR-04 | Maintainability | Separate domain models, business logic and user interaction. |
| NFR-05 | Portability | Support Java 21-compatible environments. |
| NFR-06 | Performance | Provide responsive interaction for ordinary household records. |

## 7. Business Rules

- BR-01: Electricity purchase amounts must be greater than zero.
- BR-02: Purchased electricity units must be greater than zero.
- BR-03: Remaining meter balances cannot be negative.
- BR-04: Monetary amounts are recorded in South African rand (ZAR).
- BR-05: Electricity units are measured in kilowatt-hours (kWh).
- BR-06: Each purchase record must have a unique identifier.
- BR-07: Each meter reading must have a unique identifier.
- BR-08: Consumption calculations require valid chronological readings.
- BR-09: Estimated days remaining require a positive average daily consumption rate.
- BR-10: Invalid records must be rejected with meaningful feedback.
- BR-11: Calculated consumption must not be negative.
- BR-12: Derived values must be recalculated when their underlying records change.

## 8. Calculation Requirements

### 8.1 Effective Cost per kWh

Effective cost per kWh = Amount paid / Units purchased

### 8.2 Monthly Electricity Expenditure

Monthly expenditure = Sum of purchase amounts for the
selected calendar month and year

### 8.3 Electricity Consumption

Consumption = Starting meter balance
              + Units added during the measurement period
              - Ending meter balance

### 8.4 Average Daily Consumption

Average daily consumption = Total electricity consumed
                            / Elapsed time in days

### 8.5 Estimated Days Remaining

Estimated days remaining = Latest meter balance
                           / Average daily consumption

Calculations must handle insufficient data and prevent
division by zero.

## 9. Version 1.0 Scope

### In Scope

- Java console application.
- Object-oriented programming.
- Manual electricity purchase recording.
- Manual meter balance recording.
- Purchase record management.
- Electricity expense and consumption calculations.
- Temporary in-memory storage.
- Input validation and error handling.

### Optional

- CSV export, subject to available development time.

### Out of Scope

- PostgreSQL database integration.
- Spring Boot application framework.
- Web-based user interface.
- Historical charts.
- User authentication.
- Multiple household management.
- Direct electricity meter integration.
- Appliance-level consumption monitoring.

## 10. Assumptions

- Users enter accurate electricity purchase information.
- Meter readings represent remaining prepaid electricity.
- Recorded purchases are assumed to be loaded onto the
  meter at the recorded purchase time.
- All electricity top-ups within a measurement period
  must be recorded for accurate consumption calculations.
- The application serves a single household.
- Electricity consumption estimates are based on historical
  average consumption and may differ from actual usage.

## 11. Constraints

- Version 1.0 uses Java and Maven.
- The application operates through a console interface.
- Records are stored temporarily in memory.
- Records are lost when the application terminates.
- No external electricity provider integration is required.

## 12. Acceptance Criteria

Version 1.0 will be considered functionally acceptable when:

- AC-01: Users can record valid electricity purchases.
- AC-02: Users can record valid meter balance readings.
- AC-03: Users can view, edit and delete purchase records.
- AC-04: Effective electricity cost calculations are correct.
- AC-05: Monthly expenditure calculations are correct.
- AC-06: Average daily consumption calculations are correct.
- AC-07: Remaining electricity duration can be estimated
  when sufficient valid data is available.
- AC-08: Invalid input is handled without unexpected
  application termination.
- AC-09: Insufficient data produces meaningful feedback.

## 13. Definition of Done

- All mandatory requirements are implemented.
- Business calculations are verified.
- Invalid input and edge cases are handled.
- The application compiles and executes successfully.
- Classes have clear responsibilities.
- Manual functional testing is completed.
- Project documentation is updated.
- Source code is committed to Git.

## 14. Future Development

### Version 2.0

- Spring Boot integration.
- PostgreSQL database.
- Persistent electricity records.
- Repository and service layers.

### Version 3.0

- Web-based dashboard.
- Thymeleaf templates.
- Bootstrap styling.
- Historical consumption charts.
- Automated testing with JUnit.
- Portfolio screenshots and demonstration.

## 15. Known Limitations

WattWise Lite provides estimates rather than guaranteed
predictions of future electricity consumption.

The application does not determine how much electricity
individual appliances consume using aggregate household
meter readings alone.
