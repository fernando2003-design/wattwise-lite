
package za.co.wattwise;

import za.co.wattwise.model.MeterReading;
import za.co.wattwise.repository.MeterReadingRepository;
import za.co.wattwise.service.MeterReadingService;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MeterReadingServiceDemo {

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println(" WATTWISE LITE - METER SERVICE DEMO");
        System.out.println("========================================");

        MeterReadingRepository repository =
                new MeterReadingRepository();

        MeterReadingService service =
                new MeterReadingService(repository);

        LocalDateTime now = LocalDateTime.now();

        // 1. EMPTY REPOSITORY
        printSection("1. EMPTY REPOSITORY");

        printSummary(service);

        // 2. RECORD METER READINGS
        printSection("2. RECORD METER READINGS");

        MeterReading firstReading =
                service.recordReading(
                        now.minusDays(5),
                        new BigDecimal("80.00")
                );

        MeterReading secondReading =
                service.recordReading(
                        now.minusDays(1),
                        new BigDecimal("25.50")
                );

        MeterReading thirdReading =
                service.recordReading(
                        now.minusDays(3),
                        new BigDecimal("52.75")
                );

        System.out.println("Created reading IDs: "
                + firstReading.getId() + ", "
                + secondReading.getId() + ", "
                + thirdReading.getId());

        // 3. HISTORICAL READINGS
        printSection("3. ALL METER READINGS");

        for (MeterReading reading :
                service.getAllReadings()) {

            printReading(reading);
        }

        // 4. FIND READING BY ID
        printSection("4. FIND READING BY ID");

        service.getReadingById(3)
                .ifPresent(
                        MeterReadingServiceDemo::printReading
                );

        // 5. LATEST READING
        printSection("5. LATEST METER READING");

        service.getLatestReading()
                .ifPresent(
                        MeterReadingServiceDemo::printReading
                );

        // 6. CURRENT BALANCE
        printSection("6. CURRENT ELECTRICITY BALANCE");

        printSummary(service);

        // 7. MISSING READING
        printSection("7. MISSING READING HANDLING");

        System.out.println("Reading 999 exists: "
                + service.readingExists(999));

        System.out.println("Reading 999 is empty: "
                + service.getReadingById(999).isEmpty());

        // 8. INVALID NEGATIVE BALANCE
        printSection("8. NEGATIVE BALANCE VALIDATION");

        try {

            service.recordReading(
                    now,
                    new BigDecimal("-10.00")
            );

            throw new AssertionError(
                    "Negative balance should have been rejected."
            );

        } catch (IllegalArgumentException exception) {

            System.out.println("Negative balance rejected.");

            System.out.println("Reason: "
                    + exception.getMessage());
        }

        // 9. INVALID FUTURE READING
        printSection("9. FUTURE READING VALIDATION");

        try {

            service.recordReading(
                    now.plusDays(1),
                    new BigDecimal("30.00")
            );

            throw new AssertionError(
                    "Future reading should have been rejected."
            );

        } catch (IllegalArgumentException exception) {

            System.out.println("Future reading rejected.");

            System.out.println("Reason: "
                    + exception.getMessage());
        }

        // 10. ZERO BALANCE
        printSection("10. ZERO BALANCE READING");

        MeterReading zeroReading =
                service.recordReading(
                        now,
                        new BigDecimal("0.00")
                );

        printReading(zeroReading);

        System.out.println("Current balance is present: "
                + service.getCurrentBalance().isPresent());

        printSummary(service);

        // 11. RECORD BALANCE AFTER TOP-UP
        printSection("11. BALANCE AFTER TOP-UP");

        MeterReading topUpReading =
                service.recordReading(
                        LocalDateTime.now(),
                        new BigDecimal("60.00")
                );

        printReading(topUpReading);

        // 12. FINAL SUMMARY
        printSection("12. FINAL METER READING SUMMARY");

        printSummary(service);

        System.out.println();
        System.out.println("========================================");
        System.out.println("      METER SERVICE DEMO COMPLETE");
        System.out.println("========================================");
    }

    private static void printSection(String title) {

        System.out.println();
        System.out.println("----------------------------------------");
        System.out.println(title);
        System.out.println("----------------------------------------");
    }

    private static void printReading(MeterReading reading) {

        System.out.println("ID: "
                + reading.getId());

        System.out.println("Date and time: "
                + reading.getReadingDateTime());

        System.out.println("Remaining units: "
                + reading.getRemainingUnits() + " kWh");

        System.out.println();
    }

    private static void printSummary(
            MeterReadingService service) {

        System.out.println("Total readings: "
                + service.getReadingCount());

        System.out.println("Has readings: "
                + service.hasReadings());

        System.out.println("Latest reading ID: "
                + service.getLatestReading()
                .map(MeterReading::getId)
                .map(String::valueOf)
                .orElse("Unavailable"));

        System.out.println("Current balance: "
                + service.getCurrentBalance()
                .map(balance -> balance + " kWh")
                .orElse("Unavailable"));
    }
}

