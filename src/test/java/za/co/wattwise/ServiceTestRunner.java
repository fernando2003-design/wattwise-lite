
package za.co.wattwise;

import za.co.wattwise.repository.ElectricityPurchaseRepository;
import za.co.wattwise.repository.MeterReadingRepository;
import za.co.wattwise.service.ElectricityPurchaseService;
import za.co.wattwise.service.ElectricityConsumptionService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public class ServiceTestRunner {

    private static int totalTests = 0;
    private static int passedTests = 0;
    private static int failedTests = 0;

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println(" WATTWISE LITE - SERVICE TEST RUNNER");
        System.out.println("========================================");

        // ========================================
        // EXISTING REGRESSION AND SERVICE SUITES
        // ========================================

        runTest("RG01 - Domain model regression",
                () -> ModelTestRunner.main(new String[0]));

        runTest("RG02 - Repository regression",
                () -> RepositoryTestRunner.main(new String[0]));

        runTest("SV01 - Dependency injection",
                () -> DependencyInjectionDemo.main(new String[0]));

        runTest("SV02 - Electricity purchase service",
                () -> ElectricityPurchaseServiceDemo.main(
                        new String[0]));

        runTest("SV03 - Meter reading service",
                () -> MeterReadingServiceDemo.main(
                        new String[0]));

        runTest("SV04 - Monthly expenditure",
                () -> MonthlyExpenditureDemo.main(
                        new String[0]));

        runTest("SV05 - Electricity consumption",
                () -> ElectricityConsumptionServiceDemo.main(
                        new String[0]));

        runTest("SV06 - Average daily consumption",
                () -> AverageDailyConsumptionDemo.main(
                        new String[0]));

        runTest("SV07 - Estimated days remaining",
                () -> EstimatedDaysRemainingDemo.main(
                        new String[0]));

        // ========================================
        // ADDITIONAL INDEPENDENT TESTS
        // ========================================

        testDependencyInjection();
        testPurchaseAnalytics();
        testConsumptionAnalytics();

        printSummary();

        if (failedTests > 0) {
            throw new AssertionError(
                    "One or more service verification tests failed."
            );
        }
    }

    // ========================================
    // DEPENDENCY INJECTION TESTS
    // ========================================

    private static void testDependencyInjection() {

        runTest("DI01 - Null purchase repository", () -> {

            expectException(
                    NullPointerException.class,
                    () -> new ElectricityConsumptionService(
                            null,
                            new MeterReadingRepository()
                    )
            );
        });

        runTest("DI02 - Null meter repository", () -> {

            expectException(
                    NullPointerException.class,
                    () -> new ElectricityConsumptionService(
                            new ElectricityPurchaseRepository(),
                            null
                    )
            );
        });
    }

    // ========================================
    // PURCHASE ANALYTICS TESTS
    // ========================================

    private static void testPurchaseAnalytics() {

        runTest("PA01 - Empty purchase repository", () -> {

            var repository =
                    new ElectricityPurchaseRepository();

            var service =
                    new ElectricityPurchaseService(repository);

            assertEquals(0, service.getPurchaseCount());

            assertDecimal(
                    "0.00",
                    service.calculateTotalExpenditure()
            );

            assertDecimal(
                    "0.00",
                    service.calculateTotalUnitsPurchased()
            );
        });

        runTest("PA02 - Total expenditure", () -> {

            var repository = createPurchaseRepository();

            var service =
                    new ElectricityPurchaseService(repository);

            assertDecimal(
                    "500.00",
                    service.calculateTotalExpenditure()
            );
        });

        runTest("PA03 - Total units purchased", () -> {

            var repository = createPurchaseRepository();

            var service =
                    new ElectricityPurchaseService(repository);

            assertDecimal(
                    "150.00",
                    service.calculateTotalUnitsPurchased()
            );
        });

        runTest("PA04 - Average purchase amount", () -> {

            var repository = createPurchaseRepository();

            var service =
                    new ElectricityPurchaseService(repository);

            assertDecimal(
                    "250.00",
                    service.calculateAveragePurchaseAmount()
            );
        });

        runTest("PA05 - Weighted effective cost", () -> {

            var repository = createPurchaseRepository();

            var service =
                    new ElectricityPurchaseService(repository);

            assertDecimal(
                    "3.33",
                    service.calculateAverageEffectiveCostPerKwh()
            );
        });

        runTest("PA06 - Shared repository dependency", () -> {

            var repository =
                    new ElectricityPurchaseRepository();

            var service =
                    new ElectricityPurchaseService(repository);

            assertEquals(0, service.getPurchaseCount());

            repository.create(
                    LocalDate.now(),
                    new BigDecimal("300.00"),
                    new BigDecimal("100.00")
            );

            assertEquals(1, service.getPurchaseCount());

            assertDecimal(
                    "300.00",
                    service.calculateTotalExpenditure()
            );
        });
    }

    // ========================================
    // CONSUMPTION ANALYTICS TESTS
    // ========================================


    private static void testConsumptionAnalytics() {

        runTest("CA01 - Insufficient meter readings", () -> {

            var service = createConsumptionService();

            assertEmpty(
                    service.calculateTotalConsumption()
            );

            assertEmpty(
                    service.calculateLatestConsumption()
            );
        });

        runTest("CA02 - Normal daily consumption", () -> {

            var service = createConsumptionService();

            LocalDateTime end = LocalDateTime.now();
            LocalDateTime start = end.minusDays(5);

            assertDecimal(
                    "20.00",
                    service.calculateDailyConsumptionRate(
                            new BigDecimal("100.00"),
                            start,
                            end
                    )
            );
        });

        runTest("CA03 - Zero consumption", () -> {

            var service = createConsumptionService();

            LocalDateTime end = LocalDateTime.now();

            assertDecimal(
                    "0.00",
                    service.calculateDailyConsumptionRate(
                            BigDecimal.ZERO,
                            end.minusDays(5),
                            end
                    )
            );
        });

        runTest("CA04 - Daily consumption rounding", () -> {

            var service = createConsumptionService();

            LocalDateTime end = LocalDateTime.now();

            assertDecimal(
                    "3.33",
                    service.calculateDailyConsumptionRate(
                            new BigDecimal("10.00"),
                            end.minusDays(3),
                            end
                    )
            );
        });

        runTest("CA05 - Negative consumption rejected", () -> {

            var service = createConsumptionService();

            LocalDateTime end = LocalDateTime.now();

            expectException(
                    IllegalArgumentException.class,
                    () -> service.calculateDailyConsumptionRate(
                            new BigDecimal("-10.00"),
                            end.minusDays(5),
                            end
                    )
            );
        });

        runTest("CA06 - Zero-duration interval rejected", () -> {

            var service = createConsumptionService();

            LocalDateTime now = LocalDateTime.now();

            expectException(
                    IllegalArgumentException.class,
                    () -> service.calculateDailyConsumptionRate(
                            new BigDecimal("100.00"),
                            now,
                            now
                    )
            );
        });

        runTest("CA07 - Reversed dates rejected", () -> {

            var service = createConsumptionService();

            LocalDateTime now = LocalDateTime.now();

            expectException(
                    IllegalArgumentException.class,
                    () -> service.calculateDailyConsumptionRate(
                            new BigDecimal("100.00"),
                            now,
                            now.minusDays(5)
                    )
            );
        });

        runTest("CA08 - Null consumption rejected", () -> {

            var service = createConsumptionService();

            LocalDateTime end = LocalDateTime.now();

            expectException(
                    IllegalArgumentException.class,
                    () -> service.calculateDailyConsumptionRate(
                            null,
                            end.minusDays(5),
                            end
                    )
            );
        });
    }


    // ========================================
    // TEST DATA HELPERS
    // ========================================

    private static ElectricityPurchaseRepository
    createPurchaseRepository() {

        var repository =
                new ElectricityPurchaseRepository();

        repository.create(
                LocalDate.now().minusDays(5),
                new BigDecimal("300.00"),
                new BigDecimal("100.00")
        );

        repository.create(
                LocalDate.now().minusDays(2),
                new BigDecimal("200.00"),
                new BigDecimal("50.00")
        );

        return repository;
    }

    private static ElectricityConsumptionService
    createConsumptionService() {

        return new ElectricityConsumptionService(
                new ElectricityPurchaseRepository(),
                new MeterReadingRepository()
        );
    }

    // ========================================
    // TEST EXECUTION HELPER
    // ========================================

    private static void runTest(
            String testName,
            Runnable test) {

        totalTests++;

        System.out.println();
        System.out.println("----------------------------------------");
        System.out.println("RUNNING: " + testName);
        System.out.println("----------------------------------------");

        try {

            test.run();

            passedTests++;

            System.out.println("[PASS] " + testName);

        } catch (AssertionError | Exception exception) {

            failedTests++;

            System.out.println("[FAIL] " + testName);

            System.out.println(
                    "Reason: " + exception.getMessage()
            );

            exception.printStackTrace(System.out);
        }
    }

    // ========================================
    // ASSERTION HELPERS
    // ========================================

    private static void assertEquals(
            int expected,
            int actual) {

        if (expected != actual) {

            throw new AssertionError(
                    "Expected: " + expected
                            + ", Actual: " + actual
            );
        }
    }

    private static void assertDecimal(
            String expected,
            BigDecimal actual) {

        BigDecimal expectedValue =
                new BigDecimal(expected);

        if (actual == null
                || expectedValue.compareTo(actual) != 0) {

            throw new AssertionError(
                    "Expected: " + expectedValue
                            + ", Actual: " + actual
            );
        }
    }

    private static void assertEmpty(Optional<?> actual) {

        if (actual == null || actual.isPresent()) {

            throw new AssertionError(
                    "Expected an empty Optional."
            );
        }
    }

    private static void expectException(
            Class<? extends Throwable> expectedType,
            Runnable action) {

        try {

            action.run();

        } catch (AssertionError | Exception exception) {

            if (expectedType.isInstance(exception)) {
                return;
            }

            throw new AssertionError(
                    "Unexpected exception type: "
                            + exception.getClass().getSimpleName(),
                    exception
            );
        }

        throw new AssertionError(
                "Expected exception was not thrown: "
                        + expectedType.getSimpleName()
        );
    }

    // ========================================
    // FINAL TEST SUMMARY
    // ========================================

    private static void printSummary() {

        System.out.println();
        System.out.println("========================================");
        System.out.println("       SERVICE VERIFICATION SUMMARY");
        System.out.println("========================================");

        System.out.println("Total tests: " + totalTests);
        System.out.println("Passed: " + passedTests);
        System.out.println("Failed: " + failedTests);

        double successRate =
                totalTests == 0
                        ? 0
                        : (passedTests * 100.0) / totalTests;

        System.out.printf(
                "Success rate: %.2f%%%n",
                successRate
        );

        if (failedTests == 0) {

            System.out.println(
                    "ALL SERVICE VERIFICATION CHECKS PASSED!"
            );

        } else {

            System.out.println(
                    "SERVICE VERIFICATION FAILED!"
            );
        }

        System.out.println("========================================");
    }
}
