
package za.co.wattwise;

import za.co.wattwise.model.ElectricityPurchase;
import za.co.wattwise.model.MeterReading;
import za.co.wattwise.repository.ElectricityPurchaseRepository;
import za.co.wattwise.repository.MeterReadingRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public class RepositoryDemo {

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println("    WATTWISE LITE - REPOSITORY DEMO");
        System.out.println("==========================================");

        ElectricityPurchaseRepository purchaseRepository = new ElectricityPurchaseRepository();

        MeterReadingRepository meterRepository = new MeterReadingRepository();

        LocalDate today = LocalDate.now();

        // ==========================================
        // 1. CREATE PURCHASES
        // ==========================================

        printSection("1. CREATE PURCHASES");

        ElectricityPurchase purchase1 = purchaseRepository.create(today.minusDays(5), new BigDecimal("300.00"), new BigDecimal("100.00"));

        ElectricityPurchase purchase2 = purchaseRepository.create(today.minusDays(3), new BigDecimal("450.00"), new BigDecimal("150.00"));

        ElectricityPurchase purchase3 =
                purchaseRepository.create(today.minusDays(1), new BigDecimal("200.00"), new BigDecimal("60.00"));

        System.out.println("Created purchase ID: " + purchase1.getId());

        System.out.println("Created purchase ID: " + purchase2.getId());

        System.out.println("Created purchase ID: " + purchase3.getId());

        System.out.println("Total purchases: " + purchaseRepository.count());

        // ==========================================
        // 2. READ ALL PURCHASES
        // ==========================================

        printSection("2. READ ALL PURCHASES");

        for (ElectricityPurchase purchase : purchaseRepository.findAll()) {

            printPurchase(purchase);
        }

        // ==========================================
        // 3. READ PURCHASE BY ID
        // ==========================================

        printSection("3. READ PURCHASE BY ID");

        Optional<ElectricityPurchase> result =
                purchaseRepository.findById(2);

        if (result.isPresent()) {

            System.out.println("Purchase found:");
            printPurchase(result.get());

        } else {

            System.out.println("Purchase not found.");
        }

        // ==========================================
        // 4. UPDATE PURCHASE
        // ==========================================

        printSection("4. UPDATE PURCHASE");

        ElectricityPurchase updatedPurchase = purchaseRepository.findById(1).orElseThrow();

        updatedPurchase.setAmountPaid(new BigDecimal("360.00"));

        updatedPurchase.setUnitsPurchased(new BigDecimal("120.00"));

        boolean updated = purchaseRepository.update(updatedPurchase);

        System.out.println("Update successful: " + updated);

        purchaseRepository.findById(1).ifPresent(RepositoryDemo::printPurchase);

        // ==========================================
        // 5. DELETE PURCHASE
        // ==========================================

        printSection("5. DELETE PURCHASE");

        boolean deleted =
                purchaseRepository.deleteById(2);

        System.out.println("Delete successful: " + deleted);

        System.out.println("Purchase ID 2 exists: " + purchaseRepository.existsById(2));

        System.out.println("Remaining purchases: " + purchaseRepository.count());

        // ==========================================
        // 6. AUTOMATIC ID GENERATION
        // ==========================================

        printSection("6. AUTOMATIC ID GENERATION");

        ElectricityPurchase purchase4 = purchaseRepository.create(today, new BigDecimal("150.00"), new BigDecimal("50.00"));

        System.out.println("New purchase ID: " + purchase4.getId());

        System.out.println("Deleted ID was not reused.");

        // ==========================================
        // 7. DEFENSIVE COPYING
        // ==========================================

        printSection("7. DEFENSIVE COPYING");

        ElectricityPurchase externalCopy = purchaseRepository.findById(1).orElseThrow();

        externalCopy.setAmountPaid(new BigDecimal("999.00"));

        ElectricityPurchase storedPurchase = purchaseRepository.findById(1).orElseThrow();

        System.out.println("External amount: R" + externalCopy.getAmountPaid());

        System.out.println("Stored amount: R" + storedPurchase.getAmountPaid());

        // ==========================================
        // 8. MISSING RECORDS
        // ==========================================

        printSection("8. MISSING RECORDS");

        System.out.println("Purchase ID 999 found: " + purchaseRepository.findById(999).isPresent());

        System.out.println("Delete missing purchase: " + purchaseRepository.deleteById(999));

        // ==========================================
        // 9. CREATE METER READINGS
        // ==========================================

        printSection("9. CREATE METER READINGS");

        LocalDateTime now = LocalDateTime.now();

        MeterReading reading1 =
                meterRepository.create(now.minusDays(3), new BigDecimal("100.00"));

        MeterReading reading2 =
                meterRepository.create(now.minusDays(1), new BigDecimal("60.00"));

        MeterReading reading3 = meterRepository.create(now.minusDays(2), new BigDecimal("80.00"));

        System.out.println("Created reading ID: " + reading1.getId());

        System.out.println("Created reading ID: " + reading2.getId());

        System.out.println("Created reading ID: " + reading3.getId());

        System.out.println("Total meter readings: " + meterRepository.count());

        // ==========================================
        // 10. CHRONOLOGICAL METER HISTORY
        // ==========================================

        printSection("10. CHRONOLOGICAL METER HISTORY");

        for (MeterReading reading : meterRepository.findAll()) {

            printReading(reading);
        }

        // ==========================================
        // 11. LATEST METER READING
        // ==========================================

        printSection("11. LATEST METER READING");

        meterRepository.findLatest().ifPresent(RepositoryDemo::printReading);

        // ==========================================
        // 12. FINAL REPOSITORY SUMMARY
        // ==========================================

        printSection("12. FINAL REPOSITORY SUMMARY");

        BigDecimal totalExpenditure = BigDecimal.ZERO;

        for (ElectricityPurchase purchase : purchaseRepository.findAll()) {

            totalExpenditure = totalExpenditure.add(
                    purchase.getAmountPaid()
            );
        }

        System.out.println("Total stored purchases: " + purchaseRepository.count());

        System.out.println("Total stored meter readings: " + meterRepository.count());

        System.out.println("Total stored expenditure: R" + totalExpenditure);

        System.out.println();
        System.out.println("==========================================");
        System.out.println("       REPOSITORY DEMO COMPLETE");
        System.out.println("==========================================");
    }

    private static void printSection(String title) {

        System.out.println();
        System.out.println("------------------------------------------");
        System.out.println(title);
        System.out.println("------------------------------------------");
    }

    private static void printPurchase(
            ElectricityPurchase purchase) {

        System.out.println("ID: " + purchase.getId()
                + " | Date: " + purchase.getPurchaseDate() + " | Amount: R" + purchase.getAmountPaid() + " | Units: " +
                purchase.getUnitsPurchased() + " kWh" + " | Cost: R" + purchase.calculateEffectiveCostPerKwh() + "/kWh");
    }

    private static void printReading(MeterReading reading) {

        System.out.println("ID: " + reading.getId()
                + " | Date and time: " + reading.getReadingDateTime()
                + " | Remaining: " + reading.getRemainingUnits() + " kWh");
    }
}
