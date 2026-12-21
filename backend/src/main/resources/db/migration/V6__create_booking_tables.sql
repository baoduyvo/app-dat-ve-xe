-- V6: Dat ve, thanh toan, hoan tien va ve

CREATE SEQUENCE bookings_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE bookings (
    bookings_id       BIGINT NOT NULL,
    booking_code      VARCHAR(20),
    seat_numbers      JSONB,
    total_seats       INTEGER,
    subtotal          NUMERIC(15,2),
    discount_amount   NUMERIC(15,2),
    total_price       NUMERIC(15,2),
    status            VARCHAR(50),
    payment_status    VARCHAR(50),
    passenger_name    VARCHAR(255),
    passenger_phone   VARCHAR(20),
    passenger_email   VARCHAR(255),
    notes             TEXT,
    reserved_at       TIMESTAMPTZ,
    confirmed_at      TIMESTAMPTZ,
    cancelled_at      TIMESTAMPTZ,
    expires_at        TIMESTAMPTZ,
    user_id           BIGINT NOT NULL,
    trips_id          BIGINT NOT NULL,
    dropoff_points_id BIGINT,
    pickup_points_id  BIGINT,
    created_at        TIMESTAMPTZ NOT NULL,
    updated_at        TIMESTAMPTZ NOT NULL,
    version           INTEGER NOT NULL,
    uuid              UUID NOT NULL,
    is_deleted        BOOLEAN NOT NULL,
    CONSTRAINT pk_bookings PRIMARY KEY (bookings_id),
    CONSTRAINT uk_bookings_uuid UNIQUE (uuid),
    CONSTRAINT fk_bookings_dropoff_points_id FOREIGN KEY (dropoff_points_id) REFERENCES dropoff_points (dropoff_points_id),
    CONSTRAINT fk_bookings_pickup_points_id FOREIGN KEY (pickup_points_id) REFERENCES pickup_points (pickup_points_id),
    CONSTRAINT fk_bookings_trips_id FOREIGN KEY (trips_id) REFERENCES trips (trips_id),
    CONSTRAINT fk_bookings_user_id FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT ck_bookings_payment_status CHECK (payment_status IN ('PAID', 'UNPAID')),
    CONSTRAINT ck_bookings_status CHECK (status IN ('PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED'))
);

CREATE INDEX idx_bookings_dropoff_points_id ON bookings (dropoff_points_id);
CREATE INDEX idx_bookings_pickup_points_id ON bookings (pickup_points_id);
CREATE INDEX idx_bookings_trips_id ON bookings (trips_id);
CREATE INDEX idx_bookings_user_id ON bookings (user_id);
CREATE INDEX idx_bookings_status_expires_at ON bookings (status, expires_at);

-- seat_instances duoc tao truoc bookings nen khoa ngoai duoc bo sung tai day
ALTER TABLE seat_instances
    ADD CONSTRAINT fk_seat_instances_bookings_id FOREIGN KEY (bookings_id) REFERENCES bookings (bookings_id);

CREATE SEQUENCE payments_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE payments (
    payments_id             BIGINT NOT NULL,
    transaction_id          VARCHAR(100),
    amount                  NUMERIC(15,2),
    status                  VARCHAR(50),
    payment_method          VARCHAR(50),
    provider_transaction_id VARCHAR(255),
    provider_response       JSONB,
    error_code              VARCHAR(50),
    error_message           TEXT,
    paid_at                 TIMESTAMPTZ,
    refunded_at             TIMESTAMPTZ,
    bookings_id             BIGINT NOT NULL,
    created_at              TIMESTAMPTZ NOT NULL,
    updated_at              TIMESTAMPTZ NOT NULL,
    version                 INTEGER NOT NULL,
    uuid                    UUID NOT NULL,
    is_deleted              BOOLEAN NOT NULL,
    CONSTRAINT pk_payments PRIMARY KEY (payments_id),
    CONSTRAINT uk_payments_transaction_id UNIQUE (transaction_id),
    CONSTRAINT uk_payments_uuid UNIQUE (uuid),
    CONSTRAINT fk_payments_bookings_id FOREIGN KEY (bookings_id) REFERENCES bookings (bookings_id),
    CONSTRAINT ck_payments_payment_method CHECK (payment_method IN ('VN_PAY', 'PAYPAL')),
    CONSTRAINT ck_payments_status CHECK (status IN ('PENDING', 'SUCCESS', 'REFUNDED', 'FAILED', 'INVALID'))
);

CREATE INDEX idx_payments_bookings_id ON payments (bookings_id);

CREATE SEQUENCE refunds_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE refunds (
    refunds_id       BIGINT NOT NULL,
    requested_amount NUMERIC(15,2),
    approved_amount  NUMERIC(15,2),
    cancellation_fee NUMERIC(15,2),
    status           VARCHAR(50),
    reason           VARCHAR(100),
    description      TEXT,
    requested_at     TIMESTAMPTZ,
    processed_at     TIMESTAMPTZ,
    completed_at     TIMESTAMPTZ,
    bookings_id      BIGINT NOT NULL,
    payments_id      BIGINT NOT NULL,
    requested_by     BIGINT NOT NULL,
    processed_by     BIGINT,
    created_at       TIMESTAMPTZ NOT NULL,
    updated_at       TIMESTAMPTZ NOT NULL,
    version          INTEGER NOT NULL,
    uuid             UUID NOT NULL,
    is_deleted       BOOLEAN NOT NULL,
    CONSTRAINT pk_refunds PRIMARY KEY (refunds_id),
    CONSTRAINT uk_refunds_uuid UNIQUE (uuid),
    CONSTRAINT fk_refunds_bookings_id FOREIGN KEY (bookings_id) REFERENCES bookings (bookings_id),
    CONSTRAINT fk_refunds_payments_id FOREIGN KEY (payments_id) REFERENCES payments (payments_id),
    CONSTRAINT fk_refunds_processed_by FOREIGN KEY (processed_by) REFERENCES users (user_id),
    CONSTRAINT fk_refunds_requested_by FOREIGN KEY (requested_by) REFERENCES users (user_id),
    CONSTRAINT ck_refunds_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'COMPLETED', 'FAILED'))
);

CREATE INDEX idx_refunds_bookings_id ON refunds (bookings_id);
CREATE INDEX idx_refunds_payments_id ON refunds (payments_id);
CREATE INDEX idx_refunds_processed_by ON refunds (processed_by);
CREATE INDEX idx_refunds_requested_by ON refunds (requested_by);

CREATE SEQUENCE tickets_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE tickets (
    tickets_id        BIGINT NOT NULL,
    ticket_code       VARCHAR(50) NOT NULL,
    seat_number       VARCHAR(10) NOT NULL,
    qr_code_data      TEXT NOT NULL,
    qr_code_image_url VARCHAR(500),
    passenger_name    VARCHAR(255) NOT NULL,
    passenger_phone   VARCHAR(20),
    is_used           BOOLEAN,
    issued_at         TIMESTAMPTZ,
    used_at           TIMESTAMPTZ,
    bookings_id       BIGINT NOT NULL,
    checked_in_by     BIGINT,
    created_at        TIMESTAMPTZ NOT NULL,
    updated_at        TIMESTAMPTZ NOT NULL,
    version           INTEGER NOT NULL,
    uuid              UUID NOT NULL,
    is_deleted        BOOLEAN NOT NULL,
    CONSTRAINT pk_tickets PRIMARY KEY (tickets_id),
    CONSTRAINT uk_tickets_uuid UNIQUE (uuid),
    CONSTRAINT fk_tickets_bookings_id FOREIGN KEY (bookings_id) REFERENCES bookings (bookings_id),
    CONSTRAINT fk_tickets_checked_in_by FOREIGN KEY (checked_in_by) REFERENCES users (user_id)
);

CREATE INDEX idx_tickets_bookings_id ON tickets (bookings_id);
CREATE INDEX idx_tickets_checked_in_by ON tickets (checked_in_by);
