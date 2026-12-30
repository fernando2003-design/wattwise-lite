
package za.co.wattwise;

import za.co.wattwise.model.MeterReading;
import za.co.wattwise.repository.ElectricityPurchaseRepository;
import za.co.wattwise.repository.MeterReadingRepository;
import za.co.wattwise.service.ElectricityConsumptionService;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ElectricityConsumptionServiceDemo {

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println(" WATTWISE LITE - ELECTRICITY CONSUMPTION");
        System.out.println("========================================");

        ElectricityPurchaseRepository purchaseRepository =
                new ElectricityPurchaseRepository();

        MeterReadingRepository meterRepository =
                new MeterReadingRepository();

        ElectricityConsumptionService service =
                new ElectricityConsumptionService(
                        purchaseRepository,
                        meterRepository
                );

        LocalDate baseDate =
                LocalDate.now().minusDays(15);

        // ========================================
        // 1. EMPTY REPOSITORIES
        // ========================================

        printSection("1. EMPTY REPOSITORIES");

        System.out.println("Latest consumption: "
                + service.calculateLatestConsumption());

        System.out.println("Total consumption: "
                + service.calculateTotalConsumption());

        if (service.calculateLatestConsumption().isPresent()
                || service.calculateTotalConsumption().isPresent()) {

            throw new AssertionError(
                    "Empty repositories should return Optional.empty()."
            );
        }

        // ========================================
        // 2. FIRST METER READING
        // ========================================

        printSection("2. FIRST METER READING");

        MeterReading firstReading =
                meterRepository.create(
                        baseDate.atTime(8, 0),
                        new BigDecimal("40.00")
                );

        System.out.println("Starting balance: 40.00 kWh");

        System.out.println("Latest consumption: "
                + service.calculateLatestConsumption());

        if (service.calculateLatestConsumption().isPresent()) {

            throw new AssertionError(
                    "One reading is insufficient."
            );
        }

        // ========================================
        // 3. RECORD ELECTRICITY PURCHASE
        // ========================================

        printSection("3. RECORD ELECTRICITY PURCHASE");

        purchaseRepository.create(
                baseDate.plusDays(2),
                new BigDecimal("240.00"),
                new BigDecimal("80.00")
        );

        System.out.println("Amount paid: R240.00");
        System.out.println("Units purchased: 80.00 kWh");

        // ========================================
        // 4. SECOND METER READING
        // ========================================

        printSection("4. SECOND METER READING");

        MeterReading secondReading =
                meterRepository.create(
                        baseDate.plusDays(5).atTime(8, 0),
                        new BigDecimal("20.00")
                );

        System.out.println("Ending balance: 20.00 kWh");

        // ========================================
        // 5. FIRST CONSUMPTION CALCULATION
        // ========================================

        printSection("5. FIRST CONSUMPTION CALCULATION");

        BigDecimal firstConsumption =
                service.calculateConsumption(
                        firstReading,
                        secondReading
                );

        verifyAmount(
                "Electricity consumed",
                "100.00",
                firstConsumption
        );

        // ========================================
        // 6. CALCULATE USING READING IDS
        // ========================================

        printSection("6. CALCULATE USING READING IDS");

        verifyAmount(
                "Consumption using IDs",
                "100.00",
                service.calculateConsumptionBetweenReadings(
                        firstReading.getId(),
                        secondReading.getId()
                )
        );

        // ========================================
        // 7. LATEST CONSUMPTION
        // ========================================

        printSection("7. LATEST CONSUMPTION");

        verifyAmount(
                "Latest consumption",
                "100.00",
                service.calculateLatestConsumption()
                        .orElseThrow()
        );

        // ========================================
        // 8. SECOND ELECTRICITY PURCHASE
        // ========================================

        printSection("8. SECOND ELECTRICITY PURCHASE");

        purchaseRepository.create(
                baseDate.plusDays(7),
                new BigDecimal("300.00"),
                new BigDecimal("100.00")
        );

        System.out.println("Amount paid: R300.00");
        System.out.println("Units purchased: 100.00 kWh");

        // ========================================
        // 9. THIRD METER READING
        // ========================================

        printSection("9. THIRD METER READING");

        MeterReading thirdReading =
                meterRepository.create(
                        baseDate.plusDays(10).atTime(8, 0),
                        new BigDecimal("30.00")
                );

        System.out.println("Ending balance: 30.00 kWh");

        // ========================================
        // 10. SECOND CONSUMPTION PERIOD
        // ========================================

        printSection("10. SECOND CONSUMPTION PERIOD");

        verifyAmount(
                "Second period consumption",
                "90.00",
                service.calculateConsumption(
                        secondReading,
                        thirdReading
                )
        );

        verifyAmount(
                "Latest consumption",
                "90.00",
                service.calculateLatestConsumption()
                        .orElseThrow()
        );

        // ========================================
        // 11. TOTAL CONSUMPTION
        // ========================================

        printSection("11. TOTAL CONSUMPTION");

        verifyAmount(
                "Total electricity consumed",
                "190.00",
                service.calculateTotalConsumption()
                        .orElseThrow()
        );

        // ========================================
        // 12. DATE BOUNDARY FILTERING
        // ========================================

        printSection("12. DATE BOUNDARY FILTERING");

        verifyDateBoundaries(baseDate);

        // ========================================
        // 13. CONSUMPTION WITHOUT PURCHASES
        // ========================================

        printSection("13. CONSUMPTION WITHOUT PURCHASES");

        ElectricityConsumptionService emptyPurchaseService =
                new ElectricityConsumptionService(
                        new ElectricityPurchaseRepository(),
                        new MeterReadingRepository()
                );

        MeterReading noPurchaseStart =
                new MeterReading(
                        100,
                        baseDate.atTime(8, 0),
                        new BigDecimal("100.00")
                );

        MeterReading noPurchaseEnd =
                new MeterReading(
                        101,
                        baseDate.plusDays(2).atTime(8, 0),
                        new BigDecimal("60.00")
                );

        verifyAmount(
                "Consumption without purchases",
                "40.00",
                emptyPurchaseService.calculateConsumption(
                        noPurchaseStart,
                        noPurchaseEnd
                )
        );

        // ========================================
        // 14. ZERO CONSUMPTION
        // ========================================

        printSection("14. ZERO CONSUMPTION");

        MeterReading zeroConsumptionEnd =
                new MeterReading(
                        102,
                        baseDate.plusDays(2).atTime(8, 0),
                        new BigDecimal("100.00")
                );

        verifyAmount(
                "Zero consumption",
                "0.00",
                emptyPurchaseService.calculateConsumption(
                        noPurchaseStart,
                        zeroConsumptionEnd
                )
        );

        // ========================================
        // 15. NEGATIVE CONSUMPTION VALIDATION
        // ========================================

        printSection("15. NEGATIVE CONSUMPTION VALIDATION");

        MeterReading invalidEnd =
                new MeterReading(
                        103,
                        baseDate.plusDays(2).atTime(8, 0),
                        new BigDecimal("150.00")
                );

        expectException(
                "Negative consumption rejected",
                IllegalStateException.class,
                () -> emptyPurchaseService.calculateConsumption(
                        noPurchaseStart,
                        invalidEnd
                )
        );

        // ========================================
        // 16. INVALID READING ORDER
        // ========================================

        printSection("16. INVALID READING ORDER");

        expectException(
                "Reversed reading order rejected",
                IllegalArgumentException.class,
                () -> service.calculateConsumption(
                        thirdReading,
                        firstReading
                )
        );

        expectException(
                "Identical reading times rejected",
                IllegalArgumentException.class,
                () -> service.calculateConsumption(
                        firstReading,
                        firstReading
                )
        );

        // ========================================
        // 17. MISSING READING ID
        // ========================================

        printSection("17. MISSING READING ID");

        expectException(
                "Unknown reading ID rejected",
                IllegalArgumentException.class,
                () -> service.calculateConsumptionBetweenReadings(
                        firstReading.getId(),
                        9999
                )
        );

        // ========================================
        // 18. SAME-DAY PURCHASE AMBIGUITY
        // ========================================

        printSection("18. SAME-DAY PURCHASE AMBIGUITY");

        ElectricityPurchaseRepository sameDayRepository =
                new ElectricityPurchaseRepository();

        ElectricityConsumptionService sameDayService =
                new ElectricityConsumptionService(
                        sameDayRepository,
                        new MeterReadingRepository()
                );

        sameDayRepository.create(
                baseDate,
                new BigDecimal("150.00"),
                new BigDecimal("50.00")
        );

        MeterReading sameDayStart =
                new MeterReading(
                        200,
                        baseDate.atTime(8, 0),
                        new BigDecimal("20.00")
                );

        MeterReading sameDayEnd =
                new MeterReading(
                        201,
                        baseDate.atTime(18, 0),
                        new BigDecimal("40.00")
                );

        expectException(
                "Ambiguous same-day consumption rejected",
                IllegalStateException.class,
                () -> sameDayService.calculateConsumption(
                        sameDayStart,
                        sameDayEnd
                )
        );

        // ========================================
        // 19. FINAL SUMMARY
        // ========================================

        printSection("19. FINAL SUMMARY");

        System.out.println("Total purchases: "
                + purchaseRepository.count());

        System.out.println("Total meter readings: "
                + meterRepository.count());

        verifyAmount(
                "Total units purchased",
                "180.00",
                service.calculateUnitsPurchasedBetween(
                        baseDate,
                        baseDate.plusDays(10)
                )
        );

        verifyAmount(
                "Starting meter balance",
                "40.00",
                firstReading.getRemainingUnits()
        );

        verifyAmount(
                "Latest meter balance",
                "30.00",
                thirdReading.getRemainingUnits()
        );

        verifyAmount(
                "Latest period consumption",
                "90.00",
                service.calculateLatestConsumption()
                        .orElseThrow()
        );

        verifyAmount(
                "Total recorded consumption",
                "190.00",
                service.calculateTotalConsumption()
                        .orElseThrow()
        );

        System.out.println();
        System.out.println("========================================");
        System.out.println(" ALL CONSUMPTION CHECKS PASSED!");
        System.out.println(" CONSUMPTION SERVICE DEMO COMPLETE");
        System.out.println("========================================");
    }

    // ========================================
    // VERIFY DATE BOUNDARIES
    // ========================================

    private static void verifyDateBoundaries(
            LocalDate baseDate) {

        ElectricityPurchaseRepository repository =
                new ElectricityPurchaseRepository();

        ElectricityConsumptionService service =
                new ElectricityConsumptionService(
                        repository,
                        new MeterReadingRepository()
                );

        // Before starting date: excluded.

        repository.create(
                baseDate.minusDays(1),
                new BigDecimal("30.00"),
                new BigDecimal("10.00")
        );

        // On starting date: excluded.

        repository.create(
                baseDate,
                new BigDecimal("60.00"),
                new BigDecimal("20.00")
        );

        // Inside interval: included.

        repository.create(
                baseDate.plusDays(2),
                new BigDecimal("90.00"),
                new BigDecimal("30.00")
        );

        // On ending date: included.

        repository.create(
                baseDate.plusDays(5),
                new BigDecimal("120.00"),
                new BigDecimal("40.00")
        );

        // After ending date: excluded.

        repository.create(
                baseDate.plusDays(6),
                new BigDecimal("150.00"),
                new BigDecimal("50.00")
        );

        verifyAmount(
                "Units inside date boundaries",
                "70.00",
                service.calculateUnitsPurchasedBetween(
                        baseDate,
                        baseDate.plusDays(5)
                )
        );
    }

    // ========================================
    // VERIFY NUMERIC RESULTS
    // ========================================

    private static void verifyAmount(
            String label,
            String expected,
            BigDecimal actual) {

        BigDecimal expectedValue =
                new BigDecimal(expected);

        if (expectedValue.compareTo(actual) != 0) {

            throw new AssertionError(
                    label
                            + " | Expected: " + expectedValue
                            + " | Actual: " + actual
            );
        }

        System.out.println(
                "[PASS] " + label + ": "
                        + actual + " kWh"
        );
    }

    // ========================================
    // VERIFY EXPECTED EXCEPTIONS
    // ========================================

    private static void expectException(
            String label,
            Class<? extends RuntimeException> expectedType,
            Runnable action) {

        try {

            action.run();

        } catch (RuntimeException exception) {

            if (!expectedType.isInstance(exception)) {

                throw new AssertionError(
                        "Unexpected exception type.",
                        exception
                );
            }

            System.out.println("[PASS] " + label);

            System.out.println(
                    "Reason: " + exception.getMessage()
            );

            return;
        }

        throw new AssertionError(
                "Expected exception was not thrown: " + label
        );
    }

    private static void printSection(String title) {

        System.out.println();
        System.out.println("----------------------------------------");
        System.out.println(title);
        System.out.println("----------------------------------------");
    }
}
