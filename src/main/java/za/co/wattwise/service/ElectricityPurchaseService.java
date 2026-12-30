
package za.co.wattwise.service;

import za.co.wattwise.model.ElectricityPurchase;
import za.co.wattwise.repository.ElectricityPurchaseRepository;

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

public class ElectricityPurchaseService {

    private final ElectricityPurchaseRepository repository;

    // CONSTRUCTOR INJECTION
    public ElectricityPurchaseService(
            ElectricityPurchaseRepository repository) {

        this.repository = Objects.requireNonNull(
                repository,
                "Electricity purchase repository cannot be null."
        );
    }

    // ========================================
    // CREATE
    // ========================================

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

    // ========================================
    // READ ALL
    // ========================================

    public List<ElectricityPurchase> getAllPurchases() {

        return repository.findAll();
    }

    // ========================================
    // READ BY ID
    // ========================================

    public Optional<ElectricityPurchase> getPurchaseById(int id) {

        return repository.findById(id);
    }

    // ========================================
    // UPDATE
    // ========================================

    public boolean updatePurchase(
            int id,
            LocalDate purchaseDate,
            BigDecimal amountPaid,
            BigDecimal unitsPurchased) {

        if (repository.findById(id).isEmpty()) {

            return false;
        }

        ElectricityPurchase updatedPurchase =
                new ElectricityPurchase(
                        id,
                        purchaseDate,
                        amountPaid,
                        unitsPurchased
                );

        return repository.update(updatedPurchase);
    }

    // ========================================
    // DELETE
    // ========================================

    public boolean deletePurchase(int id) {

        return repository.deleteById(id);
    }

    // ========================================
    // CHECK EXISTENCE
    // ========================================

    public boolean purchaseExists(int id) {

        return repository.findById(id).isPresent();
    }

    // ========================================
    // COUNT PURCHASES
    // ========================================

    public int getPurchaseCount() {

        return repository.count();
    }

    // ========================================
    // TOTAL EXPENDITURE
    // ========================================

    public BigDecimal calculateTotalExpenditure() {

        return sumAmounts(repository.findAll())
                .setScale(2, RoundingMode.HALF_UP);
    }

    // ========================================
    // TOTAL UNITS PURCHASED
    // ========================================

    public BigDecimal calculateTotalUnitsPurchased() {

        return sumUnits(repository.findAll());
    }

    // ========================================
    // AVERAGE PURCHASE AMOUNT
    // ========================================

    public BigDecimal calculateAveragePurchaseAmount() {

        List<ElectricityPurchase> purchases =
                repository.findAll();

        return safeDivide(
                sumAmounts(purchases),
                BigDecimal.valueOf(purchases.size())
        );
    }

    // ========================================
    // WEIGHTED EFFECTIVE COST PER KWH
    // ========================================

    public BigDecimal calculateAverageEffectiveCostPerKwh() {

        List<ElectricityPurchase> purchases =
                repository.findAll();

        return safeDivide(
                sumAmounts(purchases),
                sumUnits(purchases)
        );
    }

    // ========================================
    // GET PURCHASES BY MONTH
    // ========================================

    public List<ElectricityPurchase> getPurchasesByMonth(
            YearMonth month) {

        Objects.requireNonNull(
                month,
                "Month cannot be null."
        );

        return repository.findAll()
                .stream()
                .filter(purchase ->
                        YearMonth.from(
                                purchase.getPurchaseDate()
                        ).equals(month)
                )
                .toList();
    }

    // ========================================
    // MONTHLY EXPENDITURE
    // ========================================

    public BigDecimal calculateMonthlyExpenditure(
            YearMonth month) {

        return sumAmounts(getPurchasesByMonth(month))
                .setScale(2, RoundingMode.HALF_UP);
    }

    // ========================================
    // MONTHLY UNITS PURCHASED
    // ========================================

    public BigDecimal calculateMonthlyUnitsPurchased(
            YearMonth month) {

        return sumUnits(getPurchasesByMonth(month));
    }

    // ========================================
    // MONTHLY PURCHASE COUNT
    // ========================================

    public int getMonthlyPurchaseCount(YearMonth month) {

        return getPurchasesByMonth(month).size();
    }

    // ========================================
    // MONTHLY AVERAGE PURCHASE AMOUNT
    // ========================================

    public BigDecimal calculateMonthlyAveragePurchaseAmount(
            YearMonth month) {

        List<ElectricityPurchase> purchases =
                getPurchasesByMonth(month);

        return safeDivide(
                sumAmounts(purchases),
                BigDecimal.valueOf(purchases.size())
        );
    }

    // ========================================
    // MONTHLY EFFECTIVE COST PER KWH
    // ========================================

    public BigDecimal calculateMonthlyEffectiveCostPerKwh(
            YearMonth month) {

        List<ElectricityPurchase> purchases =
                getPurchasesByMonth(month);

        return safeDivide(
                sumAmounts(purchases),
                sumUnits(purchases)
        );
    }

    // ========================================
    // CURRENT MONTH EXPENDITURE
    // ========================================

    public BigDecimal calculateCurrentMonthExpenditure() {

        return calculateMonthlyExpenditure(
                YearMonth.now()
        );
    }

    // ========================================
    // PREVIOUS MONTH EXPENDITURE
    // ========================================

    public BigDecimal calculatePreviousMonthExpenditure() {

        return calculateMonthlyExpenditure(
                YearMonth.now().minusMonths(1)
        );
    }

    // ========================================
    // MONTHLY EXPENDITURE HISTORY
    // ========================================

    public Map<YearMonth, BigDecimal>
    getMonthlyExpenditureHistory() {

        Map<YearMonth, BigDecimal> history =
                new TreeMap<>();

        for (ElectricityPurchase purchase :
                repository.findAll()) {

            YearMonth month = YearMonth.from(
                    purchase.getPurchaseDate()
            );

            history.merge(
                    month,
                    purchase.getAmountPaid(),
                    BigDecimal::add
            );
        }

        history.replaceAll(
                (month, amount) ->
                        amount.setScale(
                                2,
                                RoundingMode.HALF_UP
                        )
        );

        return Collections.unmodifiableMap(history);
    }

    // ========================================
    // PRIVATE HELPER: SUM PURCHASE AMOUNTS
    // ========================================

    private BigDecimal sumAmounts(
            List<ElectricityPurchase> purchases) {

        BigDecimal total = BigDecimal.ZERO;

        for (ElectricityPurchase purchase : purchases) {

            total = total.add(purchase.getAmountPaid());
        }

        return total;
    }

    // ========================================
    // PRIVATE HELPER: SUM PURCHASED UNITS
    // ========================================

    private BigDecimal sumUnits(
            List<ElectricityPurchase> purchases) {

        BigDecimal total = BigDecimal.ZERO;

        for (ElectricityPurchase purchase : purchases) {

            total = total.add(
                    purchase.getUnitsPurchased()
            );
        }

        return total;
    }

    // ========================================
    // PRIVATE HELPER: SAFE DIVISION
    // ========================================

    private BigDecimal safeDivide(
            BigDecimal numerator,
            BigDecimal denominator) {

        if (denominator.compareTo(BigDecimal.ZERO) == 0) {

            return BigDecimal.ZERO.setScale(2);
        }

        return numerator.divide(
                denominator,
                2,
                RoundingMode.HALF_UP
        );
    }
}
