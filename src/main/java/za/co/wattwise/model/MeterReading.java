
package za.co.wattwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MeterReading {

    // Attributes
    private final int id;
    private final LocalDateTime readingDateTime;
    private final BigDecimal remainingUnits;

    // Constructor
    public MeterReading(int id, LocalDateTime readingDateTime, BigDecimal remainingUnits) {

        if (id <= 0) {
            throw new IllegalArgumentException("Reading ID must be greater than zero.");
        }

        validateReadingDateTime(readingDateTime);
        validateRemainingUnits(remainingUnits);

        this.id = id;
        this.readingDateTime = readingDateTime;
        this.remainingUnits = remainingUnits;
    }

    // Getters
    public int getId() {
        return id;
    }

    public LocalDateTime getReadingDateTime() {
        return readingDateTime;
    }

    public BigDecimal getRemainingUnits() {
        return remainingUnits;
    }

    // Validation methods
    private void validateReadingDateTime(LocalDateTime readingDateTime) {

        if (readingDateTime == null) {
            throw new IllegalArgumentException("Reading date and time cannot be null.");
        }

        if (readingDateTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Reading date and time cannot be in the future.");
        }
    }

    private void validateRemainingUnits(BigDecimal remainingUnits) {

        if (remainingUnits == null || remainingUnits.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Remaining units cannot be null or negative.");
        }
    }
}

