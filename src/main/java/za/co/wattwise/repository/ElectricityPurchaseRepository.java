
package za.co.wattwise.repository;

import za.co.wattwise.model.ElectricityPurchase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ElectricityPurchaseRepository {

    private final List<ElectricityPurchase> purchases = new ArrayList<>();

    private long nextId = 1;

    // CREATE WITH AUTOMATIC ID
    public ElectricityPurchase create(LocalDate purchaseDate, BigDecimal amountPaid, BigDecimal unitsPurchased) {

        if (nextId > Integer.MAX_VALUE) {
            throw new IllegalStateException("Purchase ID limit reached.");
        }

        ElectricityPurchase purchase = new ElectricityPurchase((int) nextId, purchaseDate, amountPaid, unitsPurchased);

        save(purchase);

        return purchase;
    }

    // SAVE
    public void save(ElectricityPurchase purchase) {

        if (purchase == null) {
            throw new IllegalArgumentException("Purchase cannot be null.");
        }

        if (existsById(purchase.getId())) {
            throw new IllegalArgumentException("Purchase ID already exists: " + purchase.getId());
        }

        purchases.add(copyPurchase(purchase));

        nextId = Math.max(nextId, (long) purchase.getId() + 1);
    }

    // READ ALL
    public List<ElectricityPurchase> findAll() {

        List<ElectricityPurchase> copies = new ArrayList<>();

        for (ElectricityPurchase purchase : purchases) {
            copies.add(copyPurchase(purchase));
        }

        return List.copyOf(copies);
    }

    // READ BY ID
    public Optional<ElectricityPurchase> findById(int id) {

        for (ElectricityPurchase purchase : purchases) {

            if (purchase.getId() == id) {
                return Optional.of(copyPurchase(purchase));
            }
        }

        return Optional.empty();
    }

    // UPDATE
    public boolean update(
            ElectricityPurchase updatedPurchase) {

        if (updatedPurchase == null) {
            throw new IllegalArgumentException("Updated purchase cannot be null.");
        }

        for (int i = 0; i < purchases.size(); i++) {

            if (purchases.get(i).getId() == updatedPurchase.getId()) {

                purchases.set(i, copyPurchase(updatedPurchase));

                return true;
            }
        }

        return false;
    }

    // DELETE
    public boolean deleteById(int id) {

        for (int i = 0; i < purchases.size(); i++) {

            if (purchases.get(i).getId() == id) {

                purchases.remove(i);

                return true;
            }
        }

        return false;
    }

    // CHECK EXISTENCE
    public boolean existsById(int id) {

        for (ElectricityPurchase purchase : purchases) {

            if (purchase.getId() == id) {
                return true;
            }
        }

        return false;
    }

    // COUNT RECORDS
    public int count() {
        return purchases.size();
    }

    // DEFENSIVE COPYING
    private ElectricityPurchase copyPurchase(ElectricityPurchase purchase) {

        return new ElectricityPurchase(
                purchase.getId(),
                purchase.getPurchaseDate(),
                purchase.getAmountPaid(),
                purchase.getUnitsPurchased()
        );
    }
}
