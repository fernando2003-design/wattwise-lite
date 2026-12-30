
package za.co.wattwise;

import za.co.wattwise.repository.ElectricityPurchaseRepository;
import za.co.wattwise.repository.MeterReadingRepository;
import za.co.wattwise.service.ElectricityConsumptionService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public class AverageDailyConsumptionDemo {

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

        LocalDate today = LocalDate.now();

        LocalDateTime start =
                today.minusDays(11).atTime(8, 0);

        LocalDateTime middle = start.plusDays(5);
        LocalDateTime end = start.plusDays(10);

        System.out.println(
                "========================================"
        );
        System.out.println(
                " WATTWISE LITE - DAILY CONSUMPTION"
        );
        System.out.println(
                "========================================"
        );

        // ====================================
        // 1. INSUFFICIENT DATA
        // ====================================

        printSection("1. INSUFFICIENT DATA");

        assertEmpty(
                "Empty repository - overall average",
                service.calculateAverageDailyConsumption()
        );

        assertEmpty(
                "Empty repository - latest average",
                service.calculateLatestAverageDailyConsumption()
        );

        var firstReading = meterRepository.create(
                start,
                new BigDecimal("40.00")
        );

        assertEmpty(
                "One reading - overall average",
                service.calculateAverageDailyConsumption()
        );

        assertEmpty(
                "One reading - latest average",
                service.calculateLatestAverageDailyConsumption()
        );

        // ====================================
        // 2. CREATE TEST DATA
        // ====================================

        printSection("2. CREATE TEST DATA");

        var middleReading = meterRepository.create(
                middle,
                new BigDecimal("20.00")
        );

        var lastReading = meterRepository.create(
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

        System.out.println("Three meter readings created.");
        System.out.println("Two electricity purchases created.");

        // ====================================
        // 3. ELAPSED DAYS
        // ====================================

        printSection("3. ELAPSED DAYS");

        assertDecimal(
                "Overall elapsed days",
                "10",
                service.calculateElapsedDays(start, end)
        );

        assertDecimal(
                "Latest elapsed days",
                "5",
                service.calculateElapsedDays(middle, end)
        );

        assertDecimal(
                "Fractional days",
                "2.5",
                service.calculateElapsedDays(
                        start,
                        start.plusHours(60)
                )
        );

        assertDecimal(
                "Half-day duration",
                "0.5",
                service.calculateElapsedDays(
                        start,
                        start.plusHours(12)
                )
        );

        // ====================================
        // 4. OVERALL DAILY CONSUMPTION
        // ====================================

        printSection("4. OVERALL DAILY CONSUMPTION");

        assertDecimal(
                "Total consumption",
                "190.00",
                service.calculateTotalConsumption()
                        .orElseThrow()
        );

        assertDecimal(
                "Overall daily average",
                "19.00",
                service.calculateAverageDailyConsumption()
                        .orElseThrow()
        );

        // ====================================
        // 5. LATEST DAILY CONSUMPTION
        // ====================================

        printSection("5. LATEST DAILY CONSUMPTION");

        assertDecimal(
                "Latest consumption",
                "90.00",
                service.calculateLatestConsumption()
                        .orElseThrow()
        );

        assertDecimal(
                "Latest daily average",
                "18.00",
                service.calculateLatestAverageDailyConsumption()
                        .orElseThrow()
        );

        // ====================================
        // 6. SPECIFIC READING INTERVALS
        // ====================================

        printSection("6. SPECIFIC READING INTERVALS");

        assertDecimal(
                "First period daily average",
                "20.00",
                service.calculateAverageDailyConsumption(
                        firstReading,
                        middleReading
                )
        );

        assertDecimal(
                "Second period daily average",
                "18.00",
                service.calculateAverageDailyConsumption(
                        middleReading,
                        lastReading
                )
        );

        // ====================================
        // 7. FRACTIONAL DAYS
        // ====================================

        printSection("7. FRACTIONAL DAYS");

        assertDecimal(
                "50 kWh over 2.5 days",
                "20.00",
                service.calculateDailyConsumptionRate(
                        new BigDecimal("50.00"),
                        start,
                        start.plusHours(60)
                )
        );

        assertDecimal(
                "10 kWh over 12 hours",
                "20.00",
                service.calculateDailyConsumptionRate(
                        new BigDecimal("10.00"),
                        start,
                        start.plusHours(12)
                )
        );

        // ====================================
        // 8. ROUNDING AND ZERO CONSUMPTION
        // ====================================

        printSection("8. ROUNDING AND ZERO CONSUMPTION");

        assertDecimal(
                "100 kWh over 3 days",
                "33.33",
                service.calculateDailyConsumptionRate(
                        new BigDecimal("100.00"),
                        start,
                        start.plusDays(3)
                )
        );

        assertDecimal(
                "Zero consumption",
                "0.00",
                service.calculateDailyConsumptionRate(
                        BigDecimal.ZERO,
                        start,
                        start.plusDays(1)
                )
        );

        // ====================================
        // 9. INVALID INPUTS
        // ====================================

        printSection("9. INVALID INPUTS");

        expectException(
                "Identical timestamps",
                IllegalArgumentException.class,
                () -> service.calculateElapsedDays(start, start)
        );

        expectException(
                "Reversed timestamps",
                IllegalArgumentException.class,
                () -> service.calculateElapsedDays(end, start)
        );

        expectException(
                "Null starting timestamp",
                IllegalArgumentException.class,
                () -> service.calculateElapsedDays(null, end)
        );

        expectException(
                "Null ending timestamp",
                IllegalArgumentException.class,
                () -> service.calculateElapsedDays(start, null)
        );

        expectException(
                "Negative consumption",
                IllegalArgumentException.class,
                () -> service.calculateDailyConsumptionRate(
                        new BigDecimal("-10.00"),
                        start,
                        end
                )
        );

        expectException(
                "Null consumption",
                IllegalArgumentException.class,
                () -> service.calculateDailyConsumptionRate(
                        null,
                        start,
                        end
                )
        );

        // ====================================
        // 10. FINAL SUMMARY
        // ====================================

        printSection("10. FINAL ANALYTICS SUMMARY");

        System.out.println(
                "Total consumption: "
                        + service.calculateTotalConsumption()
                        .orElseThrow()
                        + " kWh"
        );

        System.out.println(
                "Observation period: "
                        + service.calculateElapsedDays(start, end)
                        .stripTrailingZeros()
                        .toPlainString()
                        + " days"
        );

        System.out.println(
                "Overall daily average: "
                        + service.calculateAverageDailyConsumption()
                        .orElseThrow()
                        + " kWh/day"
        );

        System.out.println(
                "Latest daily average: "
                        + service.calculateLatestAverageDailyConsumption()
                        .orElseThrow()
                        + " kWh/day"
        );

        System.out.println(
                "========================================"
        );

        System.out.println(
                "ALL " + passed
                        + " DAILY CONSUMPTION CHECKS PASSED!"
        );

        System.out.println(
                "DAILY CONSUMPTION DEMO COMPLETE"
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
            BigDecimal actual) {

        BigDecimal expectedValue =
                new BigDecimal(expected);

        if (actual == null
                || expectedValue.compareTo(actual) != 0) {

            throw new AssertionError(
                    label
                            + " | Expected: " + expected
                            + " | Actual: " + actual
            );
        }

        passed++;

        System.out.println(
                "[PASS] " + label + ": "
                        + actual.toPlainString()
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
                    label + " | Expected Optional.empty()"
            );
        }

        passed++;

        System.out.println("[PASS] " + label);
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

            System.out.println("[PASS] " + label);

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
