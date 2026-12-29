
package za.co.wattwise;

import za.co.wattwise.model.ElectricityPurchase;
import za.co.wattwise.model.MeterReading;
import za.co.wattwise.repository.ElectricityPurchaseRepository;
import za.co.wattwise.repository.MeterReadingRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class RepositoryTestRunner {

    private static int passed = 0;
    private static int failed = 0;

    private static final LocalDate TODAY = LocalDate.now();
    private static final LocalDateTime NOW = LocalDateTime.now();

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println("   WATTWISE LITE - REPOSITORY TESTS");
        System.out.println("==========================================");

        testPurchaseRepository();
        testMeterReadingRepository();

        printSummary();

        if (failed > 0) {
            System.exit(1);
        }
    }

    // ==========================================
    // ELECTRICITY PURCHASE REPOSITORY TESTS
    // ==========================================

    private static void testPurchaseRepository() {

        printSection("ELECTRICITY PURCHASE REPOSITORY");

        runTest("PR01 - Empty repository", () -> {

            var repository = new ElectricityPurchaseRepository();

            assertEquals(0, repository.count());
            assertTrue(repository.findAll().isEmpty());
        });

        runTest("PR02 - Create purchase", () -> {

            var repository = new ElectricityPurchaseRepository();

            var purchase = createPurchase(repository);

            assertEquals(1, purchase.getId());
            assertEquals(1, repository.count());
        });

        runTest("PR03 - Sequential automatic IDs", () -> {

            var repository = new ElectricityPurchaseRepository();

            assertEquals(1, createPurchase(repository).getId());
            assertEquals(2, createPurchase(repository).getId());
            assertEquals(3, createPurchase(repository).getId());
        });

        runTest("PR04 - Find all purchases", () -> {

            var repository = new ElectricityPurchaseRepository();

            createPurchase(repository);
            createPurchase(repository);
            createPurchase(repository);

            assertEquals(3, repository.findAll().size());
        });

        runTest("PR05 - Find existing purchase", () -> {

            var repository = new ElectricityPurchaseRepository();

            createPurchase(repository);

            var result = repository.findById(1);

            assertTrue(result.isPresent());
            assertEquals(1, result.orElseThrow().getId());
        });

        runTest("PR06 - Find missing purchase", () -> {

            var repository = new ElectricityPurchaseRepository();

            assertTrue(repository.findById(999).isEmpty());
        });

        runTest("PR07 - Update existing purchase", () -> {

            var repository = new ElectricityPurchaseRepository();

            var purchase = createPurchase(repository);

            purchase.setAmountPaid(new BigDecimal("360.00"));
            purchase.setUnitsPurchased(new BigDecimal("120.00"));

            assertTrue(repository.update(purchase));

            var stored = repository.findById(1).orElseThrow();

            assertDecimalEquals("360.00", stored.getAmountPaid());
            assertDecimalEquals("120.00", stored.getUnitsPurchased());
            assertEquals(1, repository.count());
        });

        runTest("PR08 - Update missing purchase", () -> {

            var repository = new ElectricityPurchaseRepository();

            var purchase = new ElectricityPurchase(
                    999,
                    TODAY,
                    new BigDecimal("300.00"),
                    new BigDecimal("100.00")
            );

            assertFalse(repository.update(purchase));
            assertEquals(0, repository.count());
        });

        runTest("PR09 - Delete existing purchase", () -> {

            var repository = new ElectricityPurchaseRepository();

            createPurchase(repository);

            assertTrue(repository.deleteById(1));
            assertEquals(0, repository.count());
            assertTrue(repository.findById(1).isEmpty());
        });

        runTest("PR10 - Delete missing purchase", () -> {

            var repository = new ElectricityPurchaseRepository();

            assertFalse(repository.deleteById(999));
        });

        runTest("PR11 - Check purchase existence", () -> {

            var repository = new ElectricityPurchaseRepository();

            createPurchase(repository);

            assertTrue(repository.existsById(1));
            assertFalse(repository.existsById(999));
        });

        runTest("PR12 - Reject duplicate purchase ID", () -> {

            var repository = new ElectricityPurchaseRepository();

            var purchase = createPurchase(repository);

            expectException(
                    IllegalArgumentException.class,
                    () -> repository.save(purchase)
            );

            assertEquals(1, repository.count());
        });

        runTest("PR13 - Reject null purchase", () -> {

            var repository = new ElectricityPurchaseRepository();

            expectException(
                    IllegalArgumentException.class,
                    () -> repository.save(null)
            );

            assertEquals(0, repository.count());
        });

        runTest("PR14 - Reject null update", () -> {

            var repository = new ElectricityPurchaseRepository();

            expectException(
                    IllegalArgumentException.class,
                    () -> repository.update(null)
            );
        });

        runTest("PR15 - Automatic ID not reused after deletion", () -> {

            var repository = new ElectricityPurchaseRepository();

            createPurchase(repository);
            createPurchase(repository);

            repository.deleteById(2);

            assertEquals(3, createPurchase(repository).getId());
        });

        runTest("PR16 - Manual ID synchronises counter", () -> {

            var repository = new ElectricityPurchaseRepository();

            repository.save(new ElectricityPurchase(
                    10,
                    TODAY,
                    new BigDecimal("300.00"),
                    new BigDecimal("100.00")
            ));

            assertEquals(11, createPurchase(repository).getId());
        });

        runTest("PR17 - Lower manual ID does not reset counter", () -> {

            var repository = new ElectricityPurchaseRepository();

            repository.save(new ElectricityPurchase(
                    10,
                    TODAY,
                    new BigDecimal("300.00"),
                    new BigDecimal("100.00")
            ));

            repository.save(new ElectricityPurchase(
                    5,
                    TODAY,
                    new BigDecimal("150.00"),
                    new BigDecimal("50.00")
            ));

            assertEquals(11, createPurchase(repository).getId());
        });

        runTest("PR18 - Invalid creation preserves ID counter", () -> {

            var repository = new ElectricityPurchaseRepository();

            expectException(
                    IllegalArgumentException.class,
                    () -> repository.create(
                            TODAY,
                            new BigDecimal("-100.00"),
                            new BigDecimal("50.00")
                    )
            );

            assertEquals(0, repository.count());
            assertEquals(1, createPurchase(repository).getId());
        });

        runTest("PR19 - Defensive copying during save", () -> {

            var repository = new ElectricityPurchaseRepository();

            var original = new ElectricityPurchase(
                    1,
                    TODAY,
                    new BigDecimal("300.00"),
                    new BigDecimal("100.00")
            );

            repository.save(original);

            original.setAmountPaid(new BigDecimal("999.00"));

            var stored = repository.findById(1).orElseThrow();

            assertDecimalEquals("300.00", stored.getAmountPaid());
        });

        runTest("PR20 - Defensive copying during findById", () -> {

            var repository = new ElectricityPurchaseRepository();

            createPurchase(repository);

            var copy = repository.findById(1).orElseThrow();

            copy.setAmountPaid(new BigDecimal("999.00"));

            var stored = repository.findById(1).orElseThrow();

            assertDecimalEquals("300.00", stored.getAmountPaid());
        });

        runTest("PR21 - Defensive copying during findAll", () -> {

            var repository = new ElectricityPurchaseRepository();

            createPurchase(repository);

            var purchases = repository.findAll();

            purchases.get(0).setAmountPaid(
                    new BigDecimal("999.00")
            );

            var stored = repository.findById(1).orElseThrow();

            assertDecimalEquals("300.00", stored.getAmountPaid());
        });

        runTest("PR22 - Unmodifiable purchase collection", () -> {

            var repository = new ElectricityPurchaseRepository();

            createPurchase(repository);

            expectException(
                    UnsupportedOperationException.class,
                    () -> repository.findAll().clear()
            );

            assertEquals(1, repository.count());
        });

        runTest("PR23 - Independent repository instances", () -> {

            var first = new ElectricityPurchaseRepository();
            var second = new ElectricityPurchaseRepository();

            createPurchase(first);
            createPurchase(first);

            assertEquals(1, createPurchase(second).getId());

            assertEquals(2, first.count());
            assertEquals(1, second.count());
        });

        runTest("PR24 - Purchase ID overflow protection", () -> {

            var repository = new ElectricityPurchaseRepository();

            repository.save(new ElectricityPurchase(
                    Integer.MAX_VALUE,
                    TODAY,
                    new BigDecimal("300.00"),
                    new BigDecimal("100.00")
            ));

            expectException(
                    IllegalStateException.class,
                    () -> createPurchase(repository)
            );

            assertEquals(1, repository.count());
        });
    }

    // ==========================================
    // METER READING REPOSITORY TESTS
    // ==========================================

    private static void testMeterReadingRepository() {

        printSection("METER READING REPOSITORY");

        runTest("MR01 - Empty repository", () -> {

            var repository = new MeterReadingRepository();

            assertEquals(0, repository.count());
            assertTrue(repository.findAll().isEmpty());
        });

        runTest("MR02 - Create meter reading", () -> {

            var repository = new MeterReadingRepository();

            var reading = createReading(repository);

            assertEquals(1, reading.getId());
            assertEquals(1, repository.count());

            assertDecimalEquals(
                    "100.00",
                    reading.getRemainingUnits()
            );
        });

        runTest("MR03 - Sequential reading IDs", () -> {

            var repository = new MeterReadingRepository();

            assertEquals(1, createReading(repository).getId());
            assertEquals(2, createReading(repository).getId());
            assertEquals(3, createReading(repository).getId());
        });

        runTest("MR04 - Find existing reading", () -> {

            var repository = new MeterReadingRepository();

            createReading(repository);

            assertTrue(repository.findById(1).isPresent());
            assertEquals(
                    1,
                    repository.findById(1).orElseThrow().getId()
            );
        });

        runTest("MR05 - Find missing reading", () -> {

            var repository = new MeterReadingRepository();

            assertTrue(repository.findById(999).isEmpty());
        });

        runTest("MR06 - Check reading existence", () -> {

            var repository = new MeterReadingRepository();

            createReading(repository);

            assertTrue(repository.existsById(1));
            assertFalse(repository.existsById(999));
        });

        runTest("MR07 - Latest reading in empty repository", () -> {

            var repository = new MeterReadingRepository();

            assertTrue(repository.findLatest().isEmpty());
        });

        runTest("MR08 - Find latest chronological reading", () -> {

            var repository = new MeterReadingRepository();

            repository.create(
                    NOW.minusDays(3),
                    new BigDecimal("100.00")
            );

            repository.create(
                    NOW.minusDays(1),
                    new BigDecimal("60.00")
            );

            repository.create(
                    NOW.minusDays(2),
                    new BigDecimal("80.00")
            );

            var latest = repository.findLatest().orElseThrow();

            assertEquals(2, latest.getId());
            assertDecimalEquals("60.00", latest.getRemainingUnits());
        });

        runTest("MR09 - Chronological sorting", () -> {

            var repository = new MeterReadingRepository();

            repository.create(
                    NOW.minusDays(3),
                    new BigDecimal("100.00")
            );

            repository.create(
                    NOW.minusDays(1),
                    new BigDecimal("60.00")
            );

            repository.create(
                    NOW.minusDays(2),
                    new BigDecimal("80.00")
            );

            List<MeterReading> readings = repository.findAll();

            assertEquals(3, readings.size());
            assertEquals(1, readings.get(0).getId());
            assertEquals(3, readings.get(1).getId());
            assertEquals(2, readings.get(2).getId());
        });

        runTest("MR10 - Identical timestamps ordered by ID", () -> {

            var repository = new MeterReadingRepository();

            LocalDateTime timestamp = NOW.minusHours(1);

            repository.create(
                    timestamp,
                    new BigDecimal("100.00")
            );

            repository.create(
                    timestamp,
                    new BigDecimal("90.00")
            );

            assertEquals(
                    1,
                    repository.findAll().get(0).getId()
            );

            assertEquals(
                    2,
                    repository.findLatest().orElseThrow().getId()
            );
        });

        runTest("MR11 - Reject duplicate reading ID", () -> {

            var repository = new MeterReadingRepository();

            var reading = createReading(repository);

            expectException(
                    IllegalArgumentException.class,
                    () -> repository.save(reading)
            );

            assertEquals(1, repository.count());
        });

        runTest("MR12 - Reject null reading", () -> {

            var repository = new MeterReadingRepository();

            expectException(
                    IllegalArgumentException.class,
                    () -> repository.save(null)
            );

            assertEquals(0, repository.count());
        });

        runTest("MR13 - Invalid creation preserves ID counter", () -> {

            var repository = new MeterReadingRepository();

            expectException(
                    IllegalArgumentException.class,
                    () -> repository.create(
                            NOW.minusHours(1),
                            new BigDecimal("-10.00")
                    )
            );

            assertEquals(0, repository.count());
            assertEquals(1, createReading(repository).getId());
        });

        runTest("MR14 - Manual reading ID synchronises counter", () -> {

            var repository = new MeterReadingRepository();

            repository.save(new MeterReading(
                    10,
                    NOW.minusHours(1),
                    new BigDecimal("100.00")
            ));

            assertEquals(11, createReading(repository).getId());
        });

        runTest("MR15 - Unmodifiable reading collection", () -> {

            var repository = new MeterReadingRepository();

            createReading(repository);

            expectException(
                    UnsupportedOperationException.class,
                    () -> repository.findAll().clear()
            );

            assertEquals(1, repository.count());
        });

        runTest("MR16 - Independent ID sequences", () -> {

            var purchases = new ElectricityPurchaseRepository();
            var readings = new MeterReadingRepository();
            var secondReadings = new MeterReadingRepository();

            createPurchase(purchases);
            createPurchase(purchases);

            assertEquals(1, createReading(readings).getId());
            assertEquals(2, createReading(readings).getId());

            assertEquals(1, createReading(secondReadings).getId());
            assertEquals(3, createPurchase(purchases).getId());
        });
    }

    // ==========================================
    // TEST DATA HELPERS
    // ==========================================

    private static ElectricityPurchase createPurchase(
            ElectricityPurchaseRepository repository) {

        return repository.create(
                TODAY,
                new BigDecimal("300.00"),
                new BigDecimal("100.00")
        );
    }

    private static MeterReading createReading(
            MeterReadingRepository repository) {

        return repository.create(
                NOW.minusHours(1),
                new BigDecimal("100.00")
        );
    }

    // ==========================================
    // CUSTOM TEST FRAMEWORK
    // ==========================================

    private static void runTest(
            String testName,
            Runnable test) {

        try {

            test.run();

            passed++;

            System.out.println("[PASS] " + testName);

        } catch (AssertionError | Exception error) {

            failed++;

            System.out.println("[FAIL] " + testName);
            System.out.println("       " + error);
        }
    }

    private static void assertTrue(boolean condition) {

        if (!condition) {
            throw new AssertionError(
                    "Expected true but received false."
            );
        }
    }

    private static void assertFalse(boolean condition) {

        if (condition) {
            throw new AssertionError(
                    "Expected false but received true."
            );
        }
    }

    private static void assertEquals(
            Object expected,
            Object actual) {

        if (!Objects.equals(expected, actual)) {

            throw new AssertionError(
                    "Expected: " + expected
                            + ", Actual: " + actual
            );
        }
    }

    private static void assertDecimalEquals(
            String expected,
            BigDecimal actual) {

        BigDecimal expectedValue = new BigDecimal(expected);

        if (actual == null
                || expectedValue.compareTo(actual) != 0) {

            throw new AssertionError(
                    "Expected: " + expectedValue
                            + ", Actual: " + actual
            );
        }
    }

    private static void expectException(
            Class<? extends Exception> expectedType,
            Runnable action) {

        try {

            action.run();

        } catch (Exception exception) {

            if (expectedType.isInstance(exception)) {
                return;
            }

            throw new AssertionError(
                    "Expected " + expectedType.getSimpleName()
                            + " but received "
                            + exception.getClass().getSimpleName(),
                    exception
            );
        }

        throw new AssertionError(
                "Expected exception: "
                        + expectedType.getSimpleName()
                        + ", but no exception was thrown."
        );
    }

    private static void printSection(String title) {

        System.out.println();
        System.out.println("------------------------------------------");
        System.out.println(title);
        System.out.println("------------------------------------------");
    }

    private static void printSummary() {

        System.out.println();
        System.out.println("==========================================");
        System.out.println("              TEST SUMMARY");
        System.out.println("==========================================");

        System.out.println("Total tests: " + (passed + failed));
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);

        if (failed == 0) {
            System.out.println("ALL TESTS PASSED!");
        } else {
            System.out.println("SOME TESTS FAILED!");
        }

        System.out.println("==========================================");
    }
}
