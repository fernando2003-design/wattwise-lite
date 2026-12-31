
package za.co.wattwise;

import za.co.wattwise.model.ElectricityPurchase;
import za.co.wattwise.repository.ElectricityPurchaseRepository;
import za.co.wattwise.service.ElectricityPurchaseService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

public class ElectricityPurchaseServiceDemo {

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println(" WATTWISE LITE - PURCHASE SERVICE DEMO");
        System.out.println("========================================");

        ElectricityPurchaseRepository repository =
                new ElectricityPurchaseRepository();

        ElectricityPurchaseService service =
                new ElectricityPurchaseService(repository);


        // 1. EMPTY REPOSITORY
        printSection("1. EMPTY REPOSITORY");

        printSummary(service);

        // 2. CREATE PURCHASES
        printSection("2. RECORD PURCHASES");

        ElectricityPurchase firstPurchase =
                service.recordPurchase(
                        LocalDate.now().minusDays(5),
                        new BigDecimal("300.00"),
                        new BigDecimal("100.00")
                );

        ElectricityPurchase secondPurchase =
                service.recordPurchase(
                        LocalDate.now().minusDays(3),
                        new BigDecimal("150.00"),
                        new BigDecimal("50.00")
                );

        ElectricityPurchase thirdPurchase =
                service.recordPurchase(
                        LocalDate.now().minusDays(1),
                        new BigDecimal("250.00"),
                        new BigDecimal("80.00")
                );

        System.out.println("Created purchase IDs: "
                + firstPurchase.getId() + ", "
                + secondPurchase.getId() + ", "
                + thirdPurchase.getId());

        // 3. READ ALL PURCHASES
        printSection("3. ALL PURCHASES");

        for (ElectricityPurchase purchase :
                service.getAllPurchases()) {

            printPurchase(purchase);
        }

        // 4. READ BY ID
        printSection("4. FIND PURCHASE BY ID");

        service.getPurchaseById(2)
                .ifPresent(
                        ElectricityPurchaseServiceDemo::printPurchase
                );

        // 5. INITIAL ANALYTICS
        printSection("5. INITIAL ANALYTICS");

        printSummary(service);

        // 6. UPDATE PURCHASE
        printSection("6. UPDATE PURCHASE");

        boolean updated = service.updatePurchase(
                2,
                LocalDate.now().minusDays(3),
                new BigDecimal("180.00"),
                new BigDecimal("60.00")
        );

        System.out.println("Purchase updated: " + updated);

        service.getPurchaseById(2)
                .ifPresent(
                        ElectricityPurchaseServiceDemo::printPurchase
                );

        // 7. DELETE PURCHASE
        printSection("7. DELETE PURCHASE");

        boolean deleted = service.deletePurchase(3);

        System.out.println("Purchase deleted: " + deleted);

        System.out.println("Purchase 3 exists: "
                + service.purchaseExists(3));

        // 8. MISSING RECORDS
        printSection("8. MISSING RECORD HANDLING");

        System.out.println("Purchase 999 exists: "
                + service.purchaseExists(999));

        System.out.println("Delete missing purchase: "
                + service.deletePurchase(999));

        System.out.println("Update missing purchase: "
                + service.updatePurchase(
                999,
                LocalDate.now(),
                new BigDecimal("100.00"),
                new BigDecimal("30.00")
        ));

        // 9. INVALID PURCHASE
        printSection("9. INVALID PURCHASE VALIDATION");

        try {

            service.recordPurchase(
                    LocalDate.now(),
                    new BigDecimal("-100.00"),
                    new BigDecimal("30.00")
            );

            throw new AssertionError(
                    "Invalid purchase should have been rejected."
            );

        } catch (IllegalArgumentException exception) {

            System.out.println("Invalid purchase rejected.");

            System.out.println("Reason: "
                    + exception.getMessage());
        }

        // 10. INVALID UPDATE
        printSection("10. INVALID UPDATE VALIDATION");

        try {

            service.updatePurchase(
                    2,
                    LocalDate.now(),
                    new BigDecimal("200.00"),
                    BigDecimal.ZERO
            );

            throw new AssertionError(
                    "Invalid update should have been rejected."
            );

        } catch (IllegalArgumentException exception) {

            System.out.println("Invalid update rejected.");

            System.out.println("Reason: "
                    + exception.getMessage());
        }

        System.out.println("Original purchase preserved:");

        service.getPurchaseById(2)
                .ifPresent(
                        ElectricityPurchaseServiceDemo::printPurchase
                );

        // 11. FINAL PURCHASES
        printSection("11. FINAL PURCHASE RECORDS");

        for (ElectricityPurchase purchase :
                service.getAllPurchases()) {

            printPurchase(purchase);
        }

        // 12. FINAL ANALYTICS
        printSection("12. FINAL ANALYTICS");

        printSummary(service);

        System.out.println();
        System.out.println("========================================");
        System.out.println("     PURCHASE SERVICE DEMO COMPLETE");
        System.out.println("========================================");
    }

    private static void printSection(String title) {

        System.out.println();
        System.out.println("----------------------------------------");
        System.out.println(title);
        System.out.println("----------------------------------------");
    }

    private static void printPurchase(
            ElectricityPurchase purchase) {

        System.out.println("ID: " + purchase.getId());

        System.out.println("Date: "
                + purchase.getPurchaseDate());

        System.out.println("Amount paid: R"
                + purchase.getAmountPaid());

        System.out.println("Units purchased: "
                + purchase.getUnitsPurchased() + " kWh");

        System.out.println("Effective cost: R"
                + purchase.calculateEffectiveCostPerKwh()
                + "/kWh");

        System.out.println();
    }

    private static void printSummary(
            ElectricityPurchaseService service) {

        System.out.println("Total purchases: "
                + service.getPurchaseCount());

        System.out.println("Total expenditure: R"
                + service.calculateTotalExpenditure());

        System.out.println("Total units purchased: "
                + service.calculateTotalUnitsPurchased()
                + " kWh");

        System.out.println("Average purchase amount: R"
                + service.calculateAveragePurchaseAmount());

        System.out.println("Average effective cost: R"
                + service.calculateAverageEffectiveCostPerKwh()
                + "/kWh");
    }
}
