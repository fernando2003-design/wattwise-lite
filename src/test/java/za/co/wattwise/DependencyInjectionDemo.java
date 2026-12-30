
package za.co.wattwise;

import za.co.wattwise.model.ElectricityPurchase;
import za.co.wattwise.repository.ElectricityPurchaseRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class DependencyInjectionDemo {

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("  WATTWISE LITE - DEPENDENCY INJECTION");
        System.out.println("========================================");

        // 1. Create the dependency externally
        ElectricityPurchaseRepository repository =
                new ElectricityPurchaseRepository();

        // 2. Inject the repository into the service
        DemoPurchaseService service =
                new DemoPurchaseService(repository);

        printSection("1. CONSTRUCTOR INJECTION");

        System.out.println("Repository created successfully.");
        System.out.println("Repository injected into service.");
        System.out.println("Initial purchase count: "
                + service.getPurchaseCount());

        // 3. Add sample purchases through the service
        printSection("2. ADD ELECTRICITY PURCHASES");

        service.recordPurchase(
                LocalDate.now().minusDays(3),
                new BigDecimal("300.00"),
                new BigDecimal("100.00")
        );

        service.recordPurchase(
                LocalDate.now().minusDays(2),
                new BigDecimal("150.00"),
                new BigDecimal("50.00")
        );

        service.recordPurchase(
                LocalDate.now().minusDays(1),
                new BigDecimal("250.00"),
                new BigDecimal("80.00")
        );

        System.out.println("Three purchases recorded.");
        System.out.println("Purchase count: "
                + service.getPurchaseCount());

        // 4. Execute business logic
        printSection("3. SERVICE LAYER BUSINESS LOGIC");

        System.out.println("Total expenditure: R"
                + service.calculateTotalExpenditure());

        System.out.println("Total units purchased: "
                + service.calculateTotalUnitsPurchased()
                + " kWh");

        // 5. Share the same repository
        printSection("4. SHARED DEPENDENCY");

        DemoPurchaseService secondService =
                new DemoPurchaseService(repository);

        System.out.println("First service purchase count: "
                + service.getPurchaseCount());

        System.out.println("Second service purchase count: "
                + secondService.getPurchaseCount());

        System.out.println("Both services share the same repository.");

        // 6. Inject an independent repository
        printSection("5. INDEPENDENT DEPENDENCY");

        ElectricityPurchaseRepository independentRepository =
                new ElectricityPurchaseRepository();

        DemoPurchaseService independentService =
                new DemoPurchaseService(independentRepository);

        System.out.println("Original service purchase count: "
                + service.getPurchaseCount());

        System.out.println("Independent service purchase count: "
                + independentService.getPurchaseCount());

        // 7. Verify shared repository behaviour
        printSection("6. SHARED DATA VERIFICATION");

        secondService.recordPurchase(
                LocalDate.now(),
                new BigDecimal("100.00"),
                new BigDecimal("30.00")
        );

        System.out.println("New purchase added through second service.");

        System.out.println("First service purchase count: "
                + service.getPurchaseCount());

        System.out.println("Second service purchase count: "
                + secondService.getPurchaseCount());

        System.out.println("Independent service purchase count: "
                + independentService.getPurchaseCount());

        System.out.println("Updated total expenditure: R"
                + service.calculateTotalExpenditure());

        // 8. Verify dependency validation
        printSection("7. NULL DEPENDENCY VALIDATION");

        try {

            new DemoPurchaseService(null);

            throw new AssertionError(
                    "Null dependency should have been rejected."
            );

        } catch (NullPointerException exception) {

            System.out.println("Null dependency correctly rejected.");
            System.out.println("Exception: "
                    + exception.getMessage());
        }

        // 9. Final summary
        printSection("8. FINAL SUMMARY");

        System.out.println("Original repository records: "
                + repository.count());

        System.out.println("Independent repository records: "
                + independentRepository.count());

        System.out.println("Final expenditure: R"
                + service.calculateTotalExpenditure());

        System.out.println("Final units purchased: "
                + service.calculateTotalUnitsPurchased()
                + " kWh");

        System.out.println();
        System.out.println("========================================");
        System.out.println("   DEPENDENCY INJECTION DEMO COMPLETE");
        System.out.println("========================================");
    }

    private static void printSection(String title) {

        System.out.println();
        System.out.println("----------------------------------------");
        System.out.println(title);
        System.out.println("----------------------------------------");
    }

    // Demonstration service using constructor injection
    private static class DemoPurchaseService {

        private final ElectricityPurchaseRepository repository;

        public DemoPurchaseService(
                ElectricityPurchaseRepository repository) {

            this.repository = Objects.requireNonNull(
                    repository,
                    "Repository cannot be null."
            );
        }

        public ElectricityPurchase recordPurchase(
                LocalDate purchaseDate,
                BigDecimal amountPaid,
                BigDecimal unitsPurchased) {

            return repository.create(
                    purchaseDate,
                    amountPaid,
                    unitsPurchased
            );
        }

        public int getPurchaseCount() {

            return repository.count();
        }

        public BigDecimal calculateTotalExpenditure() {

            BigDecimal total = BigDecimal.ZERO;

            for (ElectricityPurchase purchase : repository.findAll()) {

                total = total.add(purchase.getAmountPaid());
            }

            return total;
        }

        public BigDecimal calculateTotalUnitsPurchased() {

            BigDecimal total = BigDecimal.ZERO;

            for (ElectricityPurchase purchase : repository.findAll()) {

                total = total.add(purchase.getUnitsPurchased());
            }

            return total;
        }
    }
}
