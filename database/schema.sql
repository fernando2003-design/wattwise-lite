-- =========================================

-- Table 1: Electricity Purchases
CREATE TABLE electricity_purchases
(
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    purchase_date_time TIMESTAMP      NOT NULL,
    amount_paid        NUMERIC(10, 2) NOT NULL
        CHECK (amount_paid > 0),
    units_purchased    NUMERIC(10, 3) NOT NULL
        CHECK (units_purchased > 0)
);

-- Table 2: Meter Readings
CREATE TABLE meter_readings
(
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    reading_date_time TIMESTAMP      NOT NULL,
    remaining_kwh     NUMERIC(10, 3) NOT NULL
        CHECK (remaining_kwh >= 0),
    CONSTRAINT uq_meter_reading_timestamp
        UNIQUE (reading_date_time)
);