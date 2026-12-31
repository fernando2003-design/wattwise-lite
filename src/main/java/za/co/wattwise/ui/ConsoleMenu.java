
package za.co.wattwise.ui;

import za.co.wattwise.model.ElectricityPurchase;
import za.co.wattwise.repository.ElectricityPurchaseRepository;
import za.co.wattwise.service.ElectricityPurchaseService;
import za.co.wattwise.util.InputHelper;
import za.co.wattwise.repository.MeterReadingRepository;
import za.co.wattwise.service.MeterReadingService;
import za.co.wattwise.model.MeterReading;
import za.co.wattwise.service.ElectricityConsumptionService;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Scanner;
import java.util.List;
import java.util.Optional;
import java.math.RoundingMode;
import java.time.YearMonth;

public class ConsoleMenu {

    private final Scanner scanner;
    private final InputHelper inputHelper;
    private final ElectricityPurchaseService purchaseService;
    private final MeterReadingService meterReadingService;
    private final ElectricityConsumptionService consumptionService;

    private boolean running = true;

    // CONSTRUCTOR INJECTION
    public ConsoleMenu(ElectricityPurchaseService purchaseService, MeterReadingService meterReadingService, ElectricityConsumptionService consumptionService) {

        this.scanner = new Scanner(System.in);
        this.inputHelper = new InputHelper(scanner);
        this.purchaseService = purchaseService;
        this.meterReadingService = meterReadingService;
        this.consumptionService = consumptionService;
    }

    // START APPLICATION
    public void start() {

        displayWelcomeMessage();

        while (running) {

            displayMenu();

            int choice = inputHelper.readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    addElectricityPurchase();
                    break;

                case 2:
                    viewElectricityPurchases();
                    break;

                case 3:
                    recordMeterReading();
                    break;

                case 4:
                    viewMeterReadings();
                    break;

                case 5:
                    viewCurrentElectricityBalance();
                    break;

                case 6:
                    viewElectricityExpenditure();
                    break;

                case 7:
                    viewElectricityConsumption();
                    break;

                case 8:
                    viewAverageDailyConsumption();
                    break;

                case 9:
                    viewEstimatedDaysRemaining();
                    break;

                case 10:
                    viewMonthlyExpenditure();
                    break;

                case 0:
                    running = false;
                    displayGoodbyeMessage();
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }

            System.out.println();
        }
    }

    private LocalDate readPurchaseDate() {

        while (true) {

            LocalDate purchaseDate = inputHelper.readLocalDate(
                    "Enter purchase date (YYYY-MM-DD): "
            );

            if (purchaseDate.isAfter(LocalDate.now())) {

                System.out.println(
                        "Purchase date cannot be in the future. " +
                                "Please enter today or an earlier date."
                );

                continue;
            }

            return purchaseDate;
        }
    }

    // ADD ELECTRICITY PURCHASE
    private void addElectricityPurchase() {

        System.out.println();
        System.out.println("=================================");
        System.out.println("     ADD ELECTRICITY PURCHASE");
        System.out.println("=================================");

        LocalDate purchaseDate = readPurchaseDate();

        BigDecimal amountPaid =
                inputHelper.readPositiveBigDecimal(
                        "Enter amount paid (R): "
                );

        BigDecimal unitsPurchased =
                inputHelper.readPositiveBigDecimal(
                        "Enter units purchased (kWh): "
                );

        ElectricityPurchase purchase =
                purchaseService.recordPurchase(
                        purchaseDate,
                        amountPaid,
                        unitsPurchased
                );

        System.out.println();
        System.out.println("Purchase recorded successfully!");
        System.out.println("---------------------------------");
        System.out.println("Purchase ID: " + purchase.getId());
        System.out.println("Purchase date: " + purchase.getPurchaseDate());
        System.out.println("Amount paid: R" + purchase.getAmountPaid());
        System.out.println("Units purchased: "
                + purchase.getUnitsPurchased() + " kWh");
        System.out.println("---------------------------------");
    }

    //VIEW ELECTRICITY PURCHASE
    private void viewElectricityPurchases() {
        List<ElectricityPurchase> purchases = purchaseService.getAllPurchases();

        System.out.println("\n========== ELECTRICITY PURCHASES ==========");

        if (purchases.isEmpty()) {
            System.out.println("No electricity purchases have been recorded yet.");
            return;
        }

        System.out.printf("%-5s %-15s %-15s %-15s%n",
                "ID", "DATE", "AMOUNT (R)", "UNITS (kWh)");

        System.out.println("------------------------------------------------------");

        for (ElectricityPurchase purchase : purchases) {
            System.out.printf("%-5d %-15s %-15s %-15s%n",
                    purchase.getId(),
                    purchase.getPurchaseDate(),
                    purchase.getAmountPaid(),
                    purchase.getUnitsPurchased());
        }

        System.out.println("------------------------------------------------------");
        System.out.println("Total purchases: " + purchases.size());
    }

    //RECORD METER READING

    // RECORD METER READING
    private void recordMeterReading() {

        System.out.println("\n=================================");
        System.out.println("       RECORD METER READING");
        System.out.println("=================================");

        LocalDateTime readingDateTime;

        while (true) {

            String dateTimeInput = inputHelper.readString(
                    "Enter reading date and time (YYYY-MM-DDTHH:MM): "
            );

            try {
                LocalDateTime parsedDateTime =
                        LocalDateTime.parse(dateTimeInput);

                if (meterReadingService.getAllReadings().stream()
                        .anyMatch(reading ->
                                reading.getReadingDateTime().equals(parsedDateTime))) {

                    System.out.println(
                            "A meter reading already exists for this date and time. "
                                    + "Please enter a different date and time."
                    );

                    continue;
                }

                readingDateTime = parsedDateTime;
                break;

            } catch (DateTimeParseException e) {

                System.out.println(
                        "Invalid date or time. Example: 2026-12-31T18:30"
                );
            }
        }

        BigDecimal remainingUnits;

        while (true) {

            remainingUnits = inputHelper.readBigDecimal(
                    "Enter remaining electricity units (kWh): "
            );

            if (remainingUnits.signum() >= 0) {
                break;
            }

            System.out.println("Remaining units cannot be negative.");
        }

        meterReadingService.recordReading(readingDateTime, remainingUnits);

        System.out.println("\nMeter reading recorded successfully!");
        System.out.println("---------------------------------");
        System.out.println("Reading date and time: " + readingDateTime);
        System.out.println("Remaining units: " + remainingUnits + " kWh");
        System.out.println("---------------------------------");
    }

    // VIEW METER READINGS
    private void viewMeterReadings() {
        List<MeterReading> readings = meterReadingService.getAllReadings();

        System.out.println("\n========== METER READINGS ==========");

        if (readings.isEmpty()) {
            System.out.println("No meter readings have been recorded yet.");
            return;
        }

        System.out.printf("%-5s %-20s %-20s%n",
                "ID", "DATE AND TIME", "REMAINING UNITS");

        System.out.println("------------------------------------------------");

        for (MeterReading reading : readings) {
            System.out.printf("%-5d %-20s %-20s%n",
                    reading.getId(),
                    reading.getReadingDateTime(),
                    reading.getRemainingUnits());
        }

        System.out.println("------------------------------------------------");
        System.out.println("Total readings: " + readings.size());
    }

    // VIEW CURRENT ELECTRICITY BALANCE
    private void viewCurrentElectricityBalance() {

        System.out.println("\n=================================");
        System.out.println("   CURRENT ELECTRICITY BALANCE");
        System.out.println("=================================");

        Optional<BigDecimal> currentBalance =
                meterReadingService.getCurrentBalance();

        if (currentBalance.isEmpty()) {
            System.out.println("No meter readings have been recorded yet.");
            return;
        }

        System.out.println("Current electricity balance: "
                + currentBalance.get() + " kWh");

        System.out.println("---------------------------------");
    }

    // VIEW ELECTRICITY EXPENDITURE
    private void viewElectricityExpenditure() {

        System.out.println("\n=================================");
        System.out.println("     ELECTRICITY EXPENDITURE");
        System.out.println("=================================");

        BigDecimal totalExpenditure =
                purchaseService.calculateTotalExpenditure();

        System.out.println("Total electricity expenditure: R"
                + totalExpenditure.setScale(2, RoundingMode.HALF_UP));

        System.out.println("---------------------------------");
    }

    // VIEW ELECTRICITY CONSUMPTION
    private void viewElectricityConsumption() {
        System.out.println("\n=================================");
        System.out.println("     ELECTRICITY CONSUMPTION");
        System.out.println("=================================");

        try {
            Optional<BigDecimal> totalConsumption =
                    consumptionService.calculateTotalConsumption();

            if (totalConsumption.isEmpty()) {
                System.out.println(
                        "Insufficient meter readings to calculate consumption."
                );
                System.out.println(
                        "At least two meter readings are required."
                );
                return;
            }

            System.out.println("Total electricity consumed: "
                    + totalConsumption.get() + " kWh");
            System.out.println("---------------------------------");

        } catch (IllegalStateException e) {
            System.out.println("Unable to calculate electricity consumption.");
            System.out.println(
                    "Please check that your meter readings and purchase records are correct."
            );
            System.out.println("---------------------------------");
        }
    }

    //AVERAGE DAILY CONSUMPTION
    private void viewAverageDailyConsumption() {

        System.out.println("\n--- AVERAGE DAILY CONSUMPTION ---");

        Optional<BigDecimal> averageConsumption =
                consumptionService.calculateAverageDailyConsumption();

        if (averageConsumption.isEmpty()) {

            System.out.println(
                    "At least two meter readings with sufficient " +
                            "elapsed time are required to calculate " +
                            "average daily consumption."
            );

            return;
        }

        System.out.println(
                "Average daily electricity consumption: " +
                        averageConsumption.get()
                                .setScale(2, RoundingMode.HALF_UP) +
                        " kWh/day"
        );
    }

    //ESTIMATED DAYS REMAINING
    private void viewEstimatedDaysRemaining() {

        System.out.println("\n--- ESTIMATED DAYS REMAINING ---");

        Optional<BigDecimal> estimatedDays =
                consumptionService.calculateEstimatedDaysRemaining();

        if (estimatedDays.isEmpty()) {
            System.out.println(
                    "Unable to estimate days remaining. " +
                            "At least two meter readings and a positive " +
                            "average daily consumption are required."
            );
            return;
        }

        System.out.println(
                "Estimated days of electricity remaining: " +
                        estimatedDays.get()
                                .setScale(2, RoundingMode.HALF_UP) +
                        " days"
        );
    }

    //VIEW MONTHLY EXPENDITURE
    private void viewMonthlyExpenditure() {

        System.out.println("\n--- MONTHLY ELECTRICITY EXPENDITURE ---");

        YearMonth currentMonth = YearMonth.now();

        int purchaseCount =
                purchaseService.getMonthlyPurchaseCount(currentMonth);

        if (purchaseCount == 0) {
            System.out.println(
                    "No electricity purchases recorded for " +
                            currentMonth + "."
            );
            return;
        }

        BigDecimal monthlyExpenditure =
                purchaseService.calculateMonthlyExpenditure(currentMonth);

        System.out.println("Month: " + currentMonth);

        System.out.println(
                "Total electricity expenditure: R" +
                        monthlyExpenditure.setScale(2, RoundingMode.HALF_UP)
        );

        System.out.println(
                "Number of purchases: " + purchaseCount
        );
    }

    // DISPLAY WELCOME MESSAGE
    private void displayWelcomeMessage() {

        System.out.println();
        System.out.println("=================================");
        System.out.println("       WELCOME TO WATTWISE LITE");
        System.out.println("=================================");
    }

    // DISPLAY MAIN MENU
    private void displayMenu() {

        System.out.println("============== MAIN MENU ==============");
        System.out.println("1.  Add electricity purchase");
        System.out.println("2.  View electricity purchases");
        System.out.println("3.  Record meter reading");
        System.out.println("4.  View meter readings");
        System.out.println("5.  View current electricity balance");
        System.out.println("6.  View electricity expenditure");
        System.out.println("7.  View electricity consumption");
        System.out.println("8.  View average daily consumption");
        System.out.println("9.  View estimated days remaining");
        System.out.println("10. View monthly expenditure");
        System.out.println("0.  Exit");
        System.out.println("=======================================");
    }

    // DISPLAY GOODBYE MESSAGE
    private void displayGoodbyeMessage() {

        System.out.println();
        System.out.println("Thank you for using WattWise Lite!");
        System.out.println("Goodbye.");
    }

    // APPLICATION ENTRY POINT
    public static void main(String[] args) {

        // STEP 1: CREATE REPOSITORY
        ElectricityPurchaseRepository purchaseRepository =
                new ElectricityPurchaseRepository();

        // STEP 2: CREATE SERVICE
        ElectricityPurchaseService purchaseService =
                new ElectricityPurchaseService(purchaseRepository);
        // STEP 3: CREATE REPOSITORY
        MeterReadingRepository meterReadingRepository = new MeterReadingRepository();
        //STEP 4: CREATE meterReading
        MeterReadingService meterReadingService = new MeterReadingService(meterReadingRepository);
        ElectricityConsumptionService consumptionService = new ElectricityConsumptionService(purchaseRepository, meterReadingRepository);
        // STEP 3: CREATE MENU
        ConsoleMenu menu =
                new ConsoleMenu(purchaseService, meterReadingService, consumptionService);


        // STEP 4: START APPLICATION
        menu.start();
    }
}
