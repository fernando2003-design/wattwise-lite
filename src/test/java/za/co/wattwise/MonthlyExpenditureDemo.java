
package za.co.wattwise;

import za.co.wattwise.model.ElectricityPurchase;
import za.co.wattwise.repository.ElectricityPurchaseRepository;
import za.co.wattwise.service.ElectricityPurchaseService;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;

public class MonthlyExpenditureDemo {

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println(" WATTWISE LITE - MONTHLY EXPENDITURE");
        System.out.println("========================================");

        ElectricityPurchaseRepository repository =
                new ElectricityPurchaseRepository();

        ElectricityPurchaseService service =
                new ElectricityPurchaseService(repository);

        YearMonth currentMonth = YearMonth.now();

        YearMonth previousMonth =
                currentMonth.minusMonths(1);

        YearMonth twoMonthsAgo =
                currentMonth.minusMonths(2);

        YearMonth sameMonthLastYear =
                currentMonth.minusYears(1);

        YearMonth emptyMonth =
                currentMonth.minusMonths(3);

        // 1. EMPTY REPOSITORY
        printSection("1. EMPTY REPOSITORY");

        printMonthlySummary(service, currentMonth);

        // 2. CREATE SAMPLE PURCHASES
        printSection("2. RECORD SAMPLE PURCHASES");

        service.recordPurchase(
                twoMonthsAgo.atDay(5),
                new BigDecimal("350.00"),
                new BigDecimal("110.00")
        );

        service.recordPurchase(
                twoMonthsAgo.atDay(20),
                new BigDecimal("250.00"),
                new BigDecimal("80.00")
        );

        service.recordPurchase(
                previousMonth.atDay(5),
                new BigDecimal("300.00"),
                new BigDecimal("100.00")
        );

        service.recordPurchase(
                previousMonth.atDay(20),
                new BigDecimal("400.00"),
                new BigDecimal("125.00")
        );

        ElectricityPurchase currentPurchase =
                service.recordPurchase(
                        currentMonth.atDay(1),
                        new BigDecimal("300.00"),
                        new BigDecimal("100.00")
                );

        service.recordPurchase(
                currentMonth.atDay(1),
                new BigDecimal("250.00"),
                new BigDecimal("75.00")
        );

        service.recordPurchase(
                currentMonth.atDay(1),
                new BigDecimal("300.00"),
                new BigDecimal("85.00")
        );

        service.recordPurchase(
                sameMonthLastYear.atDay(1),
                new BigDecimal("500.00"),
                new BigDecimal("160.00")
        );

        System.out.println("Total purchases recorded: "
                + service.getPurchaseCount());

        // 3. FILTER CURRENT MONTH
        printSection("3. CURRENT MONTH PURCHASES");

        for (ElectricityPurchase purchase :
                service.getPurchasesByMonth(currentMonth)) {

            System.out.println(
                    "ID: " + purchase.getId()
                            + " | Date: " + purchase.getPurchaseDate()
                            + " | Amount: R" + purchase.getAmountPaid()
                            + " | Units: " + purchase.getUnitsPurchased()
                            + " kWh"
            );
        }

        // 4. CURRENT MONTH SUMMARY
        printSection("4. CURRENT MONTH SUMMARY");

        printMonthlySummary(service, currentMonth);

        // 5. PREVIOUS MONTH SUMMARY
        printSection("5. PREVIOUS MONTH SUMMARY");

        printMonthlySummary(service, previousMonth);

        // 6. TWO MONTHS AGO
        printSection("6. TWO MONTHS AGO");

        printMonthlySummary(service, twoMonthsAgo);

        // 7. SAME MONTH LAST YEAR
        printSection("7. SAME MONTH LAST YEAR");

        printMonthlySummary(service, sameMonthLastYear);

        // 8. EMPTY MONTH
        printSection("8. MONTH WITHOUT PURCHASES");

        printMonthlySummary(service, emptyMonth);

        // 9. CONVENIENCE METHODS
        printSection("9. CONVENIENCE METHODS");

        System.out.println("Current month expenditure: R"
                + service.calculateCurrentMonthExpenditure());

        System.out.println("Previous month expenditure: R"
                + service.calculatePreviousMonthExpenditure());

        // 10. MONTHLY HISTORY
        printSection("10. MONTHLY EXPENDITURE HISTORY");

        printHistory(service);

        // 11. UPDATE PURCHASE
        printSection("11. UPDATE PURCHASE");

        boolean updated = service.updatePurchase(
                currentPurchase.getId(),
                currentMonth.atDay(1),
                new BigDecimal("360.00"),
                new BigDecimal("120.00")
        );

        System.out.println("Purchase updated: " + updated);

        printMonthlySummary(service, currentMonth);

        // 12. DELETE PURCHASE
        printSection("12. DELETE PURCHASE");

        boolean deleted = service.deletePurchase(
                currentPurchase.getId()
        );

        System.out.println("Purchase deleted: " + deleted);

        printMonthlySummary(service, currentMonth);

        // 13. NULL MONTH VALIDATION
        printSection("13. NULL MONTH VALIDATION");

        try {

            service.calculateMonthlyExpenditure(null);

            throw new AssertionError(
                    "Null month should have been rejected."
            );

        } catch (NullPointerException exception) {

            System.out.println("Null month rejected.");

            System.out.println("Reason: "
                    + exception.getMessage());
        }

        // 14. FINAL HISTORY
        printSection("14. FINAL EXPENDITURE HISTORY");

        printHistory(service);

        // 15. FINAL SUMMARY
        printSection("15. FINAL SUMMARY");

        System.out.println("Total purchases: "
                + service.getPurchaseCount());

        System.out.println("Total expenditure: R"
                + service.calculateTotalExpenditure());

        System.out.println("Total units purchased: "
                + service.calculateTotalUnitsPurchased()
                + " kWh");

        System.out.println("Current month expenditure: R"
                + service.calculateCurrentMonthExpenditure());

        System.out.println("Previous month expenditure: R"
                + service.calculatePreviousMonthExpenditure());

        System.out.println("Months with purchases: "
                + service.getMonthlyExpenditureHistory().size());

        System.out.println();
        System.out.println("========================================");
        System.out.println("    MONTHLY EXPENDITURE DEMO COMPLETE");
        System.out.println("========================================");
    }

    private static void printSection(String title) {

        System.out.println();
        System.out.println("----------------------------------------");
        System.out.println(title);
        System.out.println("----------------------------------------");
    }

    private static void printMonthlySummary(
            ElectricityPurchaseService service,
            YearMonth month) {

        System.out.println("Month: " + month);

        System.out.println("Purchase count: "
                + service.getMonthlyPurchaseCount(month));

        System.out.println("Monthly expenditure: R"
                + service.calculateMonthlyExpenditure(month));

        System.out.println("Monthly units purchased: "
                + service.calculateMonthlyUnitsPurchased(month)
                + " kWh");

        System.out.println("Average purchase amount: R"
                + service.calculateMonthlyAveragePurchaseAmount(
                month
        ));

        System.out.println("Effective cost per kWh: R"
                + service.calculateMonthlyEffectiveCostPerKwh(
                month
        ));
    }

    private static void printHistory(
            ElectricityPurchaseService service) {

        for (Map.Entry<YearMonth, BigDecimal> entry :
                service.getMonthlyExpenditureHistory().entrySet()) {

            System.out.println(
                    entry.getKey()
                            + " : R"
                            + entry.getValue()
            );
        }
    }
}
