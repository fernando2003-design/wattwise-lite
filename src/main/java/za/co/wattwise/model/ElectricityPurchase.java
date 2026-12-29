
package za.co.wattwise.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class ElectricityPurchase {

    // Attributes
    private final int id;
    private LocalDate purchaseDate;
    private BigDecimal amountPaid;
    private BigDecimal unitsPurchased;

    // Constructor
    public ElectricityPurchase(int id,
                               LocalDate purchaseDate,
                               BigDecimal amountPaid,
                               BigDecimal unitsPurchased) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Purchase ID must be greater than zero."
            );
        }

        validatePurchaseDate(purchaseDate);
        validateAmountPaid(amountPaid);
        validateUnitsPurchased(unitsPurchased);

        this.id = id;
        this.purchaseDate = purchaseDate;
        this.amountPaid = amountPaid;
        this.unitsPurchased = unitsPurchased;
    }

    // Getters
    public int getId() {
        return id;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public BigDecimal getUnitsPurchased() {
        return unitsPurchased;
    }

    // Business calculation
    public BigDecimal calculateEffectiveCostPerKwh() {
        return amountPaid.divide(
                unitsPurchased, 2, RoundingMode.HALF_UP
        );
    }

    // Setters
    public void setAmountPaid(BigDecimal amountPaid) {
        validateAmountPaid(amountPaid);
        this.amountPaid = amountPaid;
    }

    public void setUnitsPurchased(BigDecimal unitsPurchased) {
        validateUnitsPurchased(unitsPurchased);
        this.unitsPurchased = unitsPurchased;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        validatePurchaseDate(purchaseDate);
        this.purchaseDate = purchaseDate;
    }

    // Validation methods
    private void validateAmountPaid(BigDecimal amountPaid) {
        if (amountPaid == null ||
                amountPaid.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount paid must be greater than zero."
            );
        }
    }

    private void validateUnitsPurchased(BigDecimal unitsPurchased) {
        if (unitsPurchased == null ||
                unitsPurchased.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Units purchased must be greater than zero."
            );
        }
    }

    private void validatePurchaseDate(LocalDate purchaseDate) {
        if (purchaseDate == null) {
            throw new IllegalArgumentException(
                    "Purchase date cannot be null."
            );
        }

        if (purchaseDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Purchase date cannot be in the future."
            );
        }
    }
}
