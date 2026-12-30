
package za.co.wattwise.service;

import za.co.wattwise.model.ElectricityPurchase;
import za.co.wattwise.model.MeterReading;
import za.co.wattwise.repository.ElectricityPurchaseRepository;
import za.co.wattwise.repository.MeterReadingRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ElectricityConsumptionService {

    private final ElectricityPurchaseRepository purchaseRepository;
    private final MeterReadingRepository meterRepository;

    private static final BigDecimal SECONDS_PER_DAY =
            BigDecimal.valueOf(86400);

    // ========================================
    // CONSTRUCTOR INJECTION
    // ========================================

    public ElectricityConsumptionService(
            ElectricityPurchaseRepository purchaseRepository,
            MeterReadingRepository meterRepository) {

        this.purchaseRepository = Objects.requireNonNull(
                purchaseRepository,
                "Purchase repository cannot be null."
        );

        this.meterRepository = Objects.requireNonNull(
                meterRepository,
                "Meter reading repository cannot be null."
        );
    }

    // ========================================
    // CALCULATE UNITS PURCHASED BETWEEN DATES
    // ========================================

    public BigDecimal calculateUnitsPurchasedBetween(
            LocalDate startDate,
            LocalDate endDate) {

        Objects.requireNonNull(
                startDate,
                "Start date cannot be null."
        );

        Objects.requireNonNull(
                endDate,
                "End date cannot be null."
        );

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date."
            );
        }

        BigDecimal totalUnits = BigDecimal.ZERO;

        for (ElectricityPurchase purchase :
                purchaseRepository.findAll()) {

            LocalDate purchaseDate =
                    purchase.getPurchaseDate();

            // Start date excluded.
            // End date included.

            if (purchaseDate.isAfter(startDate)
                    && !purchaseDate.isAfter(endDate)) {

                totalUnits = totalUnits.add(
                        purchase.getUnitsPurchased()
                );
            }
        }

        return totalUnits;
    }

    // ========================================
    // CALCULATE CONSUMPTION BETWEEN READINGS
    // ========================================

    public BigDecimal calculateConsumption(
            MeterReading startReading,
            MeterReading endReading) {

        Objects.requireNonNull(
                startReading,
                "Starting meter reading cannot be null."
        );

        Objects.requireNonNull(
                endReading,
                "Ending meter reading cannot be null."
        );

        if (!endReading.getReadingDateTime().isAfter(
                startReading.getReadingDateTime())) {

            throw new IllegalArgumentException(
                    "Ending reading must occur after starting reading."
            );
        }

        LocalDate startDate =
                startReading.getReadingDateTime().toLocalDate();

        LocalDate endDate =
                endReading.getReadingDateTime().toLocalDate();

        // Date-only purchases cannot be reliably assigned
        // to an interval within a single calendar day.

        if (startDate.equals(endDate)) {

            boolean hasSameDayPurchase =
                    purchaseRepository.findAll()
                            .stream()
                            .anyMatch(purchase ->
                                    purchase.getPurchaseDate()
                                            .equals(startDate)
                            );

            if (hasSameDayPurchase) {

                throw new IllegalStateException(
                        "Same-day consumption is ambiguous "
                                + "because purchase times are unavailable."
                );
            }
        }

        BigDecimal unitsPurchased =
                calculateUnitsPurchasedBetween(
                        startDate,
                        endDate
                );

        BigDecimal startingBalance =
                startReading.getRemainingUnits();

        BigDecimal endingBalance =
                endReading.getRemainingUnits();

        BigDecimal consumption = startingBalance
                .add(unitsPurchased)
                .subtract(endingBalance);

        if (consumption.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalStateException(
                    "Calculated consumption cannot be negative. "
                            + "Check meter readings and purchase records."
            );
        }

        return consumption.setScale(
                2,
                RoundingMode.HALF_UP
        );
    }

    // ========================================
    // CALCULATE CONSUMPTION USING READING IDS
    // ========================================

    public BigDecimal calculateConsumptionBetweenReadings(
            int startReadingId,
            int endReadingId) {

        MeterReading startReading =
                meterRepository.findById(startReadingId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Starting reading not found: "
                                                + startReadingId
                                )
                        );

        MeterReading endReading =
                meterRepository.findById(endReadingId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Ending reading not found: "
                                                + endReadingId
                                )
                        );

        return calculateConsumption(
                startReading,
                endReading
        );
    }

    // ========================================
    // CALCULATE LATEST CONSUMPTION
    // ========================================

    public Optional<BigDecimal> calculateLatestConsumption() {

        List<MeterReading> readings =
                getChronologicalReadings();

        if (readings.size() < 2) {
            return Optional.empty();
        }

        MeterReading startReading =
                readings.get(readings.size() - 2);

        MeterReading endReading =
                readings.get(readings.size() - 1);

        return Optional.of(
                calculateConsumption(
                        startReading,
                        endReading
                )
        );
    }

    // ========================================
    // CALCULATE TOTAL RECORDED CONSUMPTION
    // ========================================

    public Optional<BigDecimal> calculateTotalConsumption() {

        List<MeterReading> readings =
                getChronologicalReadings();

        if (readings.size() < 2) {
            return Optional.empty();
        }

        MeterReading firstReading =
                readings.getFirst();

        MeterReading lastReading =
                readings.getLast();

        return Optional.of(
                calculateConsumption(
                        firstReading,
                        lastReading
                )
        );
    }

    // ========================================
    // STEP 4.7 - CALCULATE ELAPSED SECONDS
    // ========================================

    private BigDecimal calculateElapsedSeconds(
            LocalDateTime start,
            LocalDateTime end) {

        if (start == null || end == null) {

            throw new IllegalArgumentException(
                    "Start and end date-time cannot be null."
            );
        }

        if (!end.isAfter(start)) {

            throw new IllegalArgumentException(
                    "End date-time must be after start date-time."
            );
        }

        Duration duration = Duration.between(start, end);

        return BigDecimal.valueOf(duration.getSeconds())
                .add(
                        BigDecimal.valueOf(
                                duration.getNano(),
                                9
                        )
                );
    }

    // ========================================
    // CALCULATE ELAPSED DAYS
    // ========================================

    public BigDecimal calculateElapsedDays(
            LocalDateTime start,
            LocalDateTime end) {

        BigDecimal elapsedSeconds =
                calculateElapsedSeconds(start, end);

        return elapsedSeconds.divide(
                SECONDS_PER_DAY,
                10,
                RoundingMode.HALF_UP
        );
    }

    // ========================================
    // CALCULATE DAILY CONSUMPTION RATE
    // ========================================

    public BigDecimal calculateDailyConsumptionRate(
            BigDecimal consumption,
            LocalDateTime start,
            LocalDateTime end) {

        if (consumption == null
                || consumption.signum() < 0) {

            throw new IllegalArgumentException(
                    "Consumption cannot be null or negative."
            );
        }

        BigDecimal elapsedSeconds =
                calculateElapsedSeconds(start, end);

        return consumption.multiply(SECONDS_PER_DAY)
                .divide(
                        elapsedSeconds,
                        2,
                        RoundingMode.HALF_UP
                );
    }

    // ========================================
    // CALCULATE AVERAGE BETWEEN TWO READINGS
    // ========================================

    public BigDecimal calculateAverageDailyConsumption(
            MeterReading startReading,
            MeterReading endReading) {

        BigDecimal consumption =
                calculateConsumption(
                        startReading,
                        endReading
                );

        return calculateDailyConsumptionRate(
                consumption,
                startReading.getReadingDateTime(),
                endReading.getReadingDateTime()
        );
    }

    // ========================================
    // CALCULATE OVERALL AVERAGE DAILY CONSUMPTION
    // ========================================

    public Optional<BigDecimal> calculateAverageDailyConsumption() {

        List<MeterReading> readings =
                getChronologicalReadings();

        if (readings.size() < 2) {
            return Optional.empty();
        }

        return Optional.of(
                calculateAverageDailyConsumption(
                        readings.getFirst(),
                        readings.getLast()
                )
        );
    }

    // ========================================
    // CALCULATE LATEST AVERAGE DAILY CONSUMPTION
    // ========================================

    public Optional<BigDecimal> calculateLatestAverageDailyConsumption() {

        List<MeterReading> readings =
                getChronologicalReadings();

        if (readings.size() < 2) {
            return Optional.empty();
        }

        MeterReading previousReading =
                readings.get(readings.size() - 2);

        MeterReading latestReading =
                readings.getLast();

        return Optional.of(
                calculateAverageDailyConsumption(
                        previousReading,
                        latestReading
                )
        );
    }

// ========================================
// STEP 4.8 - ESTIMATED DAYS REMAINING
// ========================================

    public Optional<BigDecimal> calculateEstimatedDaysRemaining(
            BigDecimal remainingUnits,
            BigDecimal averageDailyConsumption) {

        if (remainingUnits == null
                || remainingUnits.signum() < 0) {

            throw new IllegalArgumentException(
                    "Remaining units cannot be null or negative."
            );
        }

        if (averageDailyConsumption == null
                || averageDailyConsumption.signum() < 0) {

            throw new IllegalArgumentException(
                    "Average daily consumption cannot be null or negative."
            );
        }

        // No electricity remaining.

        if (remainingUnits.signum() == 0) {

            return Optional.of(
                    BigDecimal.ZERO.setScale(2)
            );
        }

        // A finite estimate cannot be calculated
        // when historical consumption is zero.

        if (averageDailyConsumption.signum() == 0) {

            return Optional.empty();
        }

        BigDecimal estimatedDays =
                remainingUnits.divide(
                        averageDailyConsumption,
                        2,
                        RoundingMode.HALF_UP
                );

        return Optional.of(estimatedDays);
    }

// ========================================
// ESTIMATE USING OVERALL HISTORICAL AVERAGE
// ========================================

    public Optional<BigDecimal> calculateEstimatedDaysRemaining() {

        Optional<MeterReading> latestReading =
                meterRepository.findLatest();

        if (latestReading.isEmpty()) {

            return Optional.empty();
        }

        BigDecimal remainingUnits =
                latestReading.get().getRemainingUnits();

        if (remainingUnits.signum() == 0) {

            return Optional.of(
                    BigDecimal.ZERO.setScale(2)
            );
        }

        Optional<BigDecimal> averageDailyConsumption =
                calculateAverageDailyConsumption();

        return averageDailyConsumption.flatMap(
                average -> calculateEstimatedDaysRemaining(
                        remainingUnits,
                        average
                )
        );
    }

// ========================================
// ESTIMATE USING LATEST CONSUMPTION PERIOD
// ========================================

    public Optional<BigDecimal> calculateLatestEstimatedDaysRemaining() {

        Optional<MeterReading> latestReading =
                meterRepository.findLatest();

        if (latestReading.isEmpty()) {

            return Optional.empty();
        }

        BigDecimal remainingUnits =
                latestReading.get().getRemainingUnits();

        if (remainingUnits.signum() == 0) {

            return Optional.of(
                    BigDecimal.ZERO.setScale(2)
            );
        }

        Optional<BigDecimal> latestAverage =
                calculateLatestAverageDailyConsumption();

        return latestAverage.flatMap(
                average -> calculateEstimatedDaysRemaining(
                        remainingUnits,
                        average
                )
        );
    }


    // ========================================
    // PRIVATE HELPER: CHRONOLOGICAL READINGS
    // ========================================

    private List<MeterReading> getChronologicalReadings() {

        return meterRepository.findAll()
                .stream()
                .sorted(
                        Comparator.comparing(
                                MeterReading::getReadingDateTime
                        ).thenComparingInt(
                                MeterReading::getId
                        )
                )
                .toList();
    }
}
