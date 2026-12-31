
package za.co.wattwise.repository;

import za.co.wattwise.model.MeterReading;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class MeterReadingRepository {

    private final List<MeterReading> readings =
            new ArrayList<>();

    private long nextId = 1;

    // CHRONOLOGICAL ORDERING
    private static final Comparator<MeterReading> READING_ORDER =
            Comparator.comparing(MeterReading::getReadingDateTime)
                    .thenComparingInt(MeterReading::getId);

    // CREATE WITH AUTOMATIC ID
    public MeterReading create(LocalDateTime readingDateTime, BigDecimal remainingUnits) {

        if (nextId > Integer.MAX_VALUE) {
            throw new IllegalStateException("Meter reading ID limit reached.");
        }

        MeterReading reading = new MeterReading((int) nextId, readingDateTime, remainingUnits);

        save(reading);

        return reading;
    }

    // SAVE
    public void save(MeterReading reading) {

        if (reading == null) {
            throw new IllegalArgumentException("Meter reading cannot be null.");
        }

        if (existsById(reading.getId())) {
            throw new IllegalArgumentException(
                    "Meter reading ID already exists: " + reading.getId()
            );
        }

        if (existsByReadingDateTime(reading.getReadingDateTime())) {
            throw new IllegalArgumentException(
                    "A meter reading already exists for this date and time: "
                            + reading.getReadingDateTime()
            );
        }

        readings.add(reading);

        nextId = Math.max(nextId, (long) reading.getId() + 1);
    }
    // READ ALL IN CHRONOLOGICAL ORDER
    public List<MeterReading> findAll() {

        List<MeterReading> sortedReadings =
                new ArrayList<>(readings);

        sortedReadings.sort(READING_ORDER);

        return List.copyOf(sortedReadings);
    }

    // READ BY ID
    public Optional<MeterReading> findById(int id) {

        for (MeterReading reading : readings) {

            if (reading.getId() == id) {
                return Optional.of(reading);
            }
        }

        return Optional.empty();
    }

    // FIND MOST RECENT READING
    public Optional<MeterReading> findLatest() {

        return readings.stream()
                .max(READING_ORDER);
    }

    // CHECK EXISTENCE
    public boolean existsById(int id) {

        for (MeterReading reading : readings) {

            if (reading.getId() == id) {
                return true;
            }
        }

        return false;
    }
    // CHECK WHETHER A READING EXISTS FOR A DATE AND TIME
    public boolean existsByReadingDateTime(LocalDateTime readingDateTime) {

        for (MeterReading reading : readings) {

            if (reading.getReadingDateTime().equals(readingDateTime)) {
                return true;
            }
        }

        return false;
    }

    // COUNT RECORDS
    public int count() {
        return readings.size();
    }
}
