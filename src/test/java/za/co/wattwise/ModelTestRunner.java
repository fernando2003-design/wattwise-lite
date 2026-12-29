
package za.co.wattwise;

import za.co.wattwise.model.ElectricityPurchase;
import za.co.wattwise.model.MeterReading;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ModelTestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("       WATTWISE LITE - MODEL TESTS");
        System.out.println("========================================");

        testElectricityPurchase();
        testMeterReading();

        System.out.println("\n========================================");
        System.out.println("              TEST SUMMARY");
        System.out.println("========================================");
        System.out.println("Total tests: " + (passed + failed));
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);

        if (failed == 0) {
            System.out.println("ALL TESTS PASSED!");
        } else {
            System.out.println("SOME TESTS FAILED!");
            throw new AssertionError(failed + " test(s) failed.");
        }
    }

    private static void testElectricityPurchase() {

        System.out.println("\n--- ElectricityPurchase Tests ---");

        LocalDate today = LocalDate.now();

        runTest("EP01 - Valid purchase and getters", () -> {
            ElectricityPurchase purchase = createPurchase();

            assertCondition(purchase.getId() == 1);
            assertCondition(purchase.getPurchaseDate().equals(today));
            assertDecimal("300.00", purchase.getAmountPaid());
            assertDecimal("100.00", purchase.getUnitsPurchased());
        });

        runTest("EP02 - Effective cost calculation", () -> {
            ElectricityPurchase purchase = createPurchase();

            assertDecimal("3.00",
                    purchase.calculateEffectiveCostPerKwh());
        });

        runTest("EP03 - Non-terminating division", () -> {
            ElectricityPurchase purchase = new ElectricityPurchase(
                    1, today,
                    new BigDecimal("500"),
                    new BigDecimal("150")
            );

            assertDecimal("3.33",
                    purchase.calculateEffectiveCostPerKwh());
        });

        runTest("EP04 - HALF_UP rounding", () -> {
            ElectricityPurchase purchase = new ElectricityPurchase(
                    1, today,
                    new BigDecimal("10.05"),
                    new BigDecimal("10")
            );

            assertDecimal("1.01",
                    purchase.calculateEffectiveCostPerKwh());
        });

        expectException("EP05 - Zero purchase ID", () ->
                new ElectricityPurchase(
                        0, today,
                        new BigDecimal("300"),
                        new BigDecimal("100")
                )
        );

        expectException("EP06 - Null purchase date", () ->
                new ElectricityPurchase(
                        1, null,
                        new BigDecimal("300"),
                        new BigDecimal("100")
                )
        );

        expectException("EP07 - Future purchase date", () ->
                new ElectricityPurchase(
                        1, today.plusDays(1),
                        new BigDecimal("300"),
                        new BigDecimal("100")
                )
        );

        expectException("EP08 - Negative amount", () ->
                new ElectricityPurchase(
                        1, today,
                        new BigDecimal("-300"),
                        new BigDecimal("100")
                )
        );

        expectException("EP09 - Zero purchased units", () ->
                new ElectricityPurchase(
                        1, today,
                        new BigDecimal("300"),
                        BigDecimal.ZERO
                )
        );

        expectException("EP10 - Null amount", () ->
                new ElectricityPurchase(
                        1, today, null,
                        new BigDecimal("100")
                )
        );

        expectException("EP11 - Null purchased units", () ->
                new ElectricityPurchase(
                        1, today,
                        new BigDecimal("300"), null
                )
        );

        runTest("EP12 - Update amount paid", () -> {
            ElectricityPurchase purchase = createPurchase();

            purchase.setAmountPaid(new BigDecimal("350"));

            assertDecimal("350", purchase.getAmountPaid());
            assertDecimal("3.50",
                    purchase.calculateEffectiveCostPerKwh());
            assertCondition(purchase.getId() == 1);
        });

        runTest("EP13 - Update purchased units", () -> {
            ElectricityPurchase purchase = createPurchase();

            purchase.setUnitsPurchased(new BigDecimal("120"));

            assertDecimal("120", purchase.getUnitsPurchased());
            assertDecimal("2.50",
                    purchase.calculateEffectiveCostPerKwh());
        });

        runTest("EP14 - Update purchase date", () -> {
            ElectricityPurchase purchase = createPurchase();

            LocalDate yesterday = today.minusDays(1);
            purchase.setPurchaseDate(yesterday);

            assertCondition(
                    purchase.getPurchaseDate().equals(yesterday)
            );
        });

        runTest("EP15 - Invalid amount preserves state", () -> {
            ElectricityPurchase purchase = createPurchase();

            assertThrows(() ->
                    purchase.setAmountPaid(new BigDecimal("-50"))
            );

            assertDecimal("300", purchase.getAmountPaid());
        });

        runTest("EP16 - Invalid units preserve state", () -> {
            ElectricityPurchase purchase = createPurchase();

            assertThrows(() ->
                    purchase.setUnitsPurchased(BigDecimal.ZERO)
            );

            assertDecimal("100", purchase.getUnitsPurchased());
        });
    }

    private static void testMeterReading() {

        System.out.println("\n--- MeterReading Tests ---");

        LocalDateTime readingTime =
                LocalDateTime.now().minusHours(1);

        runTest("MR01 - Valid meter reading and getters", () -> {
            MeterReading reading = new MeterReading(
                    1, readingTime,
                    new BigDecimal("40")
            );

            assertCondition(reading.getId() == 1);
            assertCondition(
                    reading.getReadingDateTime().equals(readingTime)
            );
            assertDecimal("40", reading.getRemainingUnits());
        });

        runTest("MR02 - Zero remaining units", () -> {
            MeterReading reading = new MeterReading(
                    1, readingTime, BigDecimal.ZERO
            );

            assertDecimal("0", reading.getRemainingUnits());
        });

        runTest("MR03 - Decimal remaining units", () -> {
            MeterReading reading = new MeterReading(
                    1, readingTime,
                    new BigDecimal("25.75")
            );

            assertDecimal("25.75", reading.getRemainingUnits());
        });

        expectException("MR04 - Negative reading ID", () ->
                new MeterReading(
                        -1, readingTime,
                        new BigDecimal("40")
                )
        );

        expectException("MR05 - Null reading date and time", () ->
                new MeterReading(
                        1, null,
                        new BigDecimal("40")
                )
        );

        expectException("MR06 - Future reading date and time", () ->
                new MeterReading(
                        1, LocalDateTime.now().plusDays(1),
                        new BigDecimal("40")
                )
        );

        expectException("MR07 - Negative remaining units", () ->
                new MeterReading(
                        1, readingTime,
                        new BigDecimal("-10")
                )
        );

        expectException("MR08 - Null remaining units", () ->
                new MeterReading(
                        1, readingTime, null
                )
        );
    }

    // Creates a fresh purchase for independent tests
    private static ElectricityPurchase createPurchase() {
        return new ElectricityPurchase(
                1,
                LocalDate.now(),
                new BigDecimal("300.00"),
                new BigDecimal("100.00")
        );
    }

    // Executes an individual test
    private static void runTest(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Exception | AssertionError e) {
            failed++;
            System.out.println("[FAIL] " + name);
            System.out.println("       " + e.getMessage());
        }
    }

    // Executes a test that expects an exception
    private static void expectException(
            String name, Runnable test) {

        runTest(name, () -> assertThrows(test));
    }

    // Verifies that a condition is true
    private static void assertCondition(boolean condition) {
        if (!condition) {
            throw new AssertionError("Condition was false.");
        }
    }

    // Verifies numerical equality
    private static void assertDecimal(
            String expected, BigDecimal actual) {

        if (actual == null ||
                new BigDecimal(expected).compareTo(actual) != 0) {

            throw new AssertionError(
                    "Expected " + expected + " but received " + actual
            );
        }
    }

    // Verifies that invalid input throws the expected exception
    private static void assertThrows(Runnable operation) {
        try {
            operation.run();
        } catch (IllegalArgumentException e) {
            return;
        }

        throw new AssertionError(
                "Expected IllegalArgumentException was not thrown."
        );
    }
}

