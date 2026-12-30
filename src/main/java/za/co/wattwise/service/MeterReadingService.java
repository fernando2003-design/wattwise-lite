
package za.co.wattwise.service;

import za.co.wattwise.model.MeterReading;
import za.co.wattwise.repository.MeterReadingRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class MeterReadingService {

    private final MeterReadingRepository repository;

    // CONSTRUCTOR INJECTION
    public MeterReadingService(
            MeterReadingRepository repository) {

        this.repository = Objects.requireNonNull(
                repository,
                "Meter reading repository cannot be null."
        );
    }

    // ========================================
    // RECORD METER READING
    // ========================================

    public MeterReading recordReading(
            LocalDateTime readingDateTime,
            BigDecimal remainingUnits) {

        return repository.create(
                readingDateTime,
                remainingUnits
        );
    }

    // ========================================
    // GET ALL READINGS
    // ========================================

    public List<MeterReading> getAllReadings() {

        return repository.findAll();
    }

    // ========================================
    // GET READING BY ID
    // ========================================

    public Optional<MeterReading> getReadingById(int id) {

        return repository.findById(id);
    }

    // ========================================
    // GET LATEST READING
    // ========================================

    public Optional<MeterReading> getLatestReading() {

        return repository.findLatest();
    }

    // ========================================
    // GET CURRENT ELECTRICITY BALANCE
    // ========================================

    public Optional<BigDecimal> getCurrentBalance() {

        return getLatestReading()
                .map(MeterReading::getRemainingUnits);
    }

    // ========================================
    // CHECK WHETHER READING EXISTS
    // ========================================

    public boolean readingExists(int id) {

        return repository.existsById(id);
    }

    // ========================================
    // COUNT METER READINGS
    // ========================================

    public int getReadingCount() {

        return repository.count();
    }

    // ========================================
    // CHECK WHETHER ANY READINGS EXIST
    // ========================================

    public boolean hasReadings() {

        return getReadingCount() > 0;
    }
}
