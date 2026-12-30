
package za.co.wattwise;

import za.co.wattwise.repository.ElectricityPurchaseRepository;
import za.co.wattwise.repository.MeterReadingRepository;
import za.co.wattwise.service.ElectricityConsumptionService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public class EstimatedDaysRemainingDemo {

    private static int passed = 0;

    public static void main(String[] args) {

        ElectricityPurchaseRepository purchaseRepository =
                new ElectricityPurchaseRepository();

        MeterReadingRepository meterRepository =
                new MeterReadingRepository();

        ElectricityConsumptionService service =
                new ElectricityConsumptionService(
                        purchaseRepository,
                        meterRepository
                );

        LocalDateTime start =
                LocalDate.now()
                        .minusDays(11)
                        .atTime(8, 0);

        LocalDateTime middle = start.plusDays(5);
        LocalDateTime end = start.plusDays(10);

        System.out.println(
                "========================================"
        );

        System.out.println(
                " WATTWISE LITE - ESTIMATED DAYS REMAINING"
        );

        System.out.println(
                "========================================"
        );

        // ====================================
        // 1. DIRECT CALCULATIONS
        // ====================================

        printSection("1. DIRECT CALCULATIONS");

        assertDecimal(
                "100 kWh at 20 kWh/day",
                "5.00",
                service.calculateEstimatedDaysRemaining(
                        new BigDecimal("100.00"),
                        new BigDecimal("20.00")
                )
        );

        assertDecimal(
                "30 kWh at 19 kWh/day",
                "1.58",
                service.calculateEstimatedDaysRemaining(
                        new BigDecimal("30.00"),
                        new BigDecimal("19.00")
                )
        );

        assertDecimal(
                "10 kWh at 20 kWh/day",
                "0.50",
                service.calculateEstimatedDaysRemaining(
                        new BigDecimal("10.00"),
                        new BigDecimal("20.00")
                )
        );

        assertDecimal(
                "75 kWh at 12.5 kWh/day",
                "6.00",
                service.calculateEstimatedDaysRemaining(
                        new BigDecimal("75.00"),
                        new BigDecimal("12.50")
                )
        );

        assertDecimal(
                "Rounding to two decimal places",
                "3.33",
                service.calculateEstimatedDaysRemaining(
                        new BigDecimal("10.00"),
                        new BigDecimal("3.00")
                )
        );

        // ====================================
        // 2. ZERO VALUES
        // ====================================

        printSection("2. ZERO VALUES");

        assertDecimal(
                "Zero remaining electricity",
                "0.00",
                service.calculateEstimatedDaysRemaining(
                        BigDecimal.ZERO,
                        new BigDecimal("20.00")
                )
        );

        assertEmpty(
                "Zero average daily consumption",
                service.calculateEstimatedDaysRemaining(
                        new BigDecimal("100.00"),
                        BigDecimal.ZERO
                )
        );

        assertDecimal(
                "Both balance and consumption are zero",
                "0.00",
                service.calculateEstimatedDaysRemaining(
                        BigDecimal.ZERO,
                        BigDecimal.ZERO
                )
        );

        // ====================================
        // 3. INVALID INPUTS
        // ====================================

        printSection("3. INVALID INPUTS");

        expectException(
                "Negative remaining units",
                IllegalArgumentException.class,
                () -> service.calculateEstimatedDaysRemaining(
                        new BigDecimal("-10.00"),
                        new BigDecimal("20.00")
                )
        );

        expectException(
                "Negative daily consumption",
                IllegalArgumentException.class,
                () -> service.calculateEstimatedDaysRemaining(
                        new BigDecimal("100.00"),
                        new BigDecimal("-20.00")
                )
        );

        expectException(
                "Null remaining units",
                IllegalArgumentException.class,
                () -> service.calculateEstimatedDaysRemaining(
                        null,
                        new BigDecimal("20.00")
                )
        );

        expectException(
                "Null daily consumption",
                IllegalArgumentException.class,
                () -> service.calculateEstimatedDaysRemaining(
                        new BigDecimal("100.00"),
                        null
                )
        );

        // ====================================
        // 4. INSUFFICIENT HISTORICAL DATA
        // ====================================

        printSection("4. INSUFFICIENT HISTORICAL DATA");

        assertEmpty(
                "No readings - overall estimate",
                service.calculateEstimatedDaysRemaining()
        );

        assertEmpty(
                "No readings - latest estimate",
                service.calculateLatestEstimatedDaysRemaining()
        );

        meterRepository.create(
                start,
                new BigDecimal("40.00")
        );

        assertEmpty(
                "One reading - overall estimate",
                service.calculateEstimatedDaysRemaining()
        );

        assertEmpty(
                "One reading - latest estimate",
                service.calculateLatestEstimatedDaysRemaining()
        );

        // ====================================
        // 5. CREATE HOUSEHOLD TEST DATA
        // ====================================

        printSection("5. CREATE HOUSEHOLD TEST DATA");

        meterRepository.create(
                middle,
                new BigDecimal("20.00")
        );

        meterRepository.create(
                end,
                new BigDecimal("30.00")
        );

        purchaseRepository.create(
                start.toLocalDate().plusDays(2),
                new BigDecimal("240.00"),
                new BigDecimal("80.00")
        );

        purchaseRepository.create(
                middle.toLocalDate().plusDays(2),
                new BigDecimal("300.00"),
                new BigDecimal("100.00")
        );

        System.out.println(
                "Three meter readings recorded."
        );

        System.out.println(
                "Two electricity purchases recorded."
        );

        // ====================================
        // 6. HISTORICAL PREDICTIONS
        // ====================================

        printSection("6. HISTORICAL PREDICTIONS");

        assertDecimal(
                "Overall daily consumption",
                "19.00",
                service.calculateAverageDailyConsumption()
        );

        assertDecimal(
                "Latest daily consumption",
                "18.00",
                service.calculateLatestAverageDailyConsumption()
        );

        assertDecimal(
                "Overall estimated days remaining",
                "1.58",
                service.calculateEstimatedDaysRemaining()
        );

        assertDecimal(
                "Latest estimated days remaining",
                "1.67",
                service.calculateLatestEstimatedDaysRemaining()
        );

        // ====================================
        // 7. ZERO HISTORICAL CONSUMPTION
        // ====================================

        printSection("7. ZERO HISTORICAL CONSUMPTION");

        MeterReadingRepository zeroUsageRepository =
                new MeterReadingRepository();

        ElectricityConsumptionService zeroUsageService =
                new ElectricityConsumptionService(
                        new ElectricityPurchaseRepository(),
                        zeroUsageRepository
                );

        zeroUsageRepository.create(
                start,
                new BigDecimal("50.00")
        );

        zeroUsageRepository.create(
                middle,
                new BigDecimal("50.00")
        );

        assertDecimal(
                "Zero historical consumption rate",
                "0.00",
                zeroUsageService.calculateAverageDailyConsumption()
        );

        assertEmpty(
                "Zero usage - overall estimate unavailable",
                zeroUsageService.calculateEstimatedDaysRemaining()
        );

        assertEmpty(
                "Zero usage - latest estimate unavailable",
                zeroUsageService.calculateLatestEstimatedDaysRemaining()
        );

        // ====================================
        // 8. ELECTRICITY DEPLETED
        // ====================================

        printSection("8. ELECTRICITY DEPLETED");

        MeterReadingRepository depletedRepository =
                new MeterReadingRepository();

        ElectricityConsumptionService depletedService =
                new ElectricityConsumptionService(
                        new ElectricityPurchaseRepository(),
                        depletedRepository
                );

        depletedRepository.create(
                start,
                new BigDecimal("20.00")
        );

        depletedRepository.create(
                middle,
                BigDecimal.ZERO
        );

        assertDecimal(
                "Depleted balance - overall estimate",
                "0.00",
                depletedService.calculateEstimatedDaysRemaining()
        );

        assertDecimal(
                "Depleted balance - latest estimate",
                "0.00",
                depletedService.calculateLatestEstimatedDaysRemaining()
        );

        // ====================================
        // 9. SINGLE ZERO-BALANCE READING
        // ====================================

        printSection("9. SINGLE ZERO-BALANCE READING");

        MeterReadingRepository singleReadingRepository =
                new MeterReadingRepository();

        ElectricityConsumptionService singleReadingService =
                new ElectricityConsumptionService(
                        new ElectricityPurchaseRepository(),
                        singleReadingRepository
                );

        singleReadingRepository.create(
                start,
                BigDecimal.ZERO
        );

        assertDecimal(
                "Single zero reading - overall estimate",
                "0.00",
                singleReadingService.calculateEstimatedDaysRemaining()
        );

        assertDecimal(
                "Single zero reading - latest estimate",
                "0.00",
                singleReadingService.calculateLatestEstimatedDaysRemaining()
        );

        // ====================================
        // 10. FINAL ANALYTICS SUMMARY
        // ====================================

        printSection("10. FINAL ANALYTICS SUMMARY");

        System.out.println(
                "Total recorded consumption: "
                        + service.calculateTotalConsumption()
                        .orElseThrow()
                        + " kWh"
        );

        System.out.println(
                "Latest meter balance: "
                        + meterRepository.findLatest()
                        .orElseThrow()
                        .getRemainingUnits()
                        + " kWh"
        );

        System.out.println(
                "Overall daily consumption: "
                        + service.calculateAverageDailyConsumption()
                        .orElseThrow()
                        + " kWh/day"
        );

        System.out.println(
                "Latest daily consumption: "
                        + service.calculateLatestAverageDailyConsumption()
                        .orElseThrow()
                        + " kWh/day"
        );

        System.out.println(
                "Overall estimated days remaining: "
                        + service.calculateEstimatedDaysRemaining()
                        .orElseThrow()
                        + " days"
        );

        System.out.println(
                "Latest estimated days remaining: "
                        + service.calculateLatestEstimatedDaysRemaining()
                        .orElseThrow()
                        + " days"
        );

        System.out.println();

        System.out.println(
                "========================================"
        );

        System.out.println(
                "ALL " + passed
                        + " ESTIMATION CHECKS PASSED!"
        );

        System.out.println(
                "ESTIMATED DAYS REMAINING DEMO COMPLETE"
        );

        System.out.println(
                "========================================"
        );
    }

    // ========================================
    // ASSERT DECIMAL VALUES
    // ========================================

    private static void assertDecimal(
            String label,
            String expected,
            Optional<BigDecimal> actual) {

        BigDecimal expectedValue =
                new BigDecimal(expected);

        if (actual.isEmpty()
                || expectedValue.compareTo(actual.get()) != 0) {

            throw new AssertionError(
                    label
                            + " | Expected: " + expected
                            + " | Actual: " + actual
            );
        }

        passed++;

        System.out.println(
                "[PASS] " + label
                        + ": "
                        + actual.get().toPlainString()
        );
    }

    // ========================================
    // ASSERT EMPTY OPTIONAL
    // ========================================

    private static void assertEmpty(
            String label,
            Optional<?> actual) {

        if (actual == null || actual.isPresent()) {

            throw new AssertionError(
                    label
                            + " | Expected Optional.empty()"
            );
        }

        passed++;

        System.out.println(
                "[PASS] " + label
        );
    }

    // ========================================
    // ASSERT EXPECTED EXCEPTION
    // ========================================

    private static void expectException(
            String label,
            Class<? extends Exception> expectedType,
            Runnable action) {

        try {

            action.run();

        } catch (Exception exception) {

            if (!expectedType.isInstance(exception)) {

                throw new AssertionError(
                        "Unexpected exception type: " + label,
                        exception
                );
            }

            passed++;

            System.out.println(
                    "[PASS] " + label
            );

            System.out.println(
                    "       Reason: " + exception.getMessage()
            );

            return;
        }

        throw new AssertionError(
                "Expected exception was not thrown: " + label
        );
    }

    // ========================================
    // PRINT SECTION
    // ========================================

    private static void printSection(String title) {

        System.out.println();

        System.out.println(
                "----------------------------------------"
        );

        System.out.println(title);

        System.out.println(
                "----------------------------------------"
        );
    }
}
