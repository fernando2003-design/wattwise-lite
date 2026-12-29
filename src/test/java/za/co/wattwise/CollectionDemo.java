package za.co.wattwise;
import za.co.wattwise.model.ElectricityPurchase;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CollectionDemo {

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("   WATTWISE LITE - COLLECTIONS DEMO");
        System.out.println("========================================");

        // 1. Create an empty collection
        List<ElectricityPurchase> purchases = new ArrayList<>();

        System.out.println("\nInitial size: " + purchases.size());
        System.out.println("Is empty: " + purchases.isEmpty());

        // 2. Create electricity purchase objects
        ElectricityPurchase purchase1 = new ElectricityPurchase(
                1,
                LocalDate.now(),
                new BigDecimal("300.00"),
                new BigDecimal("100.00")
        );

        ElectricityPurchase purchase2 = new ElectricityPurchase(
                2,
                LocalDate.now(),
                new BigDecimal("500.00"),
                new BigDecimal("150.00")
        );

        ElectricityPurchase purchase3 = new ElectricityPurchase(
                3,
                LocalDate.now(),
                new BigDecimal("200.00"),
                new BigDecimal("80.00")
        );

        // 3. Add objects to the collection
        purchases.add(purchase1);
        purchases.add(purchase2);
        purchases.add(purchase3);

        System.out.println("\nAfter adding purchases:");
        System.out.println("Total purchases: " + purchases.size());

        // 4. Display all purchases
        displayPurchases(purchases);

        // 5. Retrieve a purchase by index
        ElectricityPurchase firstPurchase = purchases.get(0);

        System.out.println("\nFirst purchase:");
        System.out.println("ID: " + firstPurchase.getId());
        System.out.println("Amount: R" + firstPurchase.getAmountPaid());

        // 6. Search for a purchase by ID
        int searchId = 2;

        System.out.println("\nSearching for purchase ID: " + searchId);

        boolean found = false;

        for (ElectricityPurchase purchase : purchases) {
            if (purchase.getId() == searchId) {
                System.out.println("Purchase found!");
                System.out.println("Amount: R" + purchase.getAmountPaid());
                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println("Purchase not found.");
        }

        // 7. Modify an existing purchase
        purchases.get(0).setAmountPaid(new BigDecimal("350.00"));

        System.out.println("\nAfter updating purchase ID 1:");
        displayPurchases(purchases);

        // 8. Calculate total expenditure
        BigDecimal totalExpenditure = BigDecimal.ZERO;

        for (ElectricityPurchase purchase : purchases) {
            totalExpenditure = totalExpenditure.add(
                    purchase.getAmountPaid()
            );
        }

        System.out.println("\nTotal expenditure: R" + totalExpenditure);

        // 9. Remove an element by index
        ElectricityPurchase removedPurchase = purchases.remove(1);

        System.out.println("\nRemoved purchase ID: "
                + removedPurchase.getId());

        System.out.println("After deletion:");
        displayPurchases(purchases);

        // 10. Display the final collection size
        System.out.println("\nFinal collection size: " + purchases.size());

        // 11. Clear the collection
        purchases.clear();

        System.out.println("After clear(): " + purchases.size());
        System.out.println("Is empty: " + purchases.isEmpty());

        System.out.println("\n========================================");
        System.out.println("       COLLECTIONS DEMO COMPLETE");
        System.out.println("========================================");
    }

    private static void displayPurchases(
            List<ElectricityPurchase> purchases) {

        for (ElectricityPurchase purchase : purchases) {

            System.out.println(
                    "ID: " + purchase.getId()
                            + " | Amount: R" + purchase.getAmountPaid()
                            + " | Units: " + purchase.getUnitsPurchased()
                            + " kWh"
                            + " | Cost: R"
                            + purchase.calculateEffectiveCostPerKwh()
                            + "/kWh"
            );
        }
    }
}
