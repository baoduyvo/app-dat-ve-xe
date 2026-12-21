-- V7: Khuyen mai

CREATE SEQUENCE promotions_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE promotions (
    promotions_id        BIGINT NOT NULL,
    code                 VARCHAR(50) NOT NULL,
    description          TEXT,
    discount_type        VARCHAR(50) NOT NULL,
    discount_value       NUMERIC(15,2) NOT NULL,
    min_order_amount     NUMERIC(15,2),
    max_discount_amount  NUMERIC(15,2),
    usage_limit          INTEGER,
    used_count           INTEGER,
    per_user_limit       INTEGER,
    valid_from           TIMESTAMPTZ NOT NULL,
    valid_to             TIMESTAMPTZ NOT NULL,
    applicable_routes    JSONB,
    applicable_operators JSONB,
    is_active            BOOLEAN,
    created_at           TIMESTAMPTZ NOT NULL,
    updated_at           TIMESTAMPTZ NOT NULL,
    version              INTEGER NOT NULL,
    uuid                 UUID NOT NULL,
    is_deleted           BOOLEAN NOT NULL,
    CONSTRAINT pk_promotions PRIMARY KEY (promotions_id),
    CONSTRAINT uk_promotions_code UNIQUE (code),
    CONSTRAINT uk_promotions_uuid UNIQUE (uuid),
    CONSTRAINT ck_promotions_discount_type CHECK (discount_type IN ('PERCENTAGE', 'FIXED_AMOUNT'))
);

CREATE SEQUENCE booking_promotions_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE booking_promotions (
    booking_promotions_id BIGINT NOT NULL,
    discount_amount       NUMERIC(15,2) NOT NULL,
    applied_at            TIMESTAMPTZ,
    promotion_id          BIGINT NOT NULL,
    bookings_id           BIGINT NOT NULL,
    created_at            TIMESTAMPTZ NOT NULL,
    updated_at            TIMESTAMPTZ NOT NULL,
    version               INTEGER NOT NULL,
    uuid                  UUID NOT NULL,
    is_deleted            BOOLEAN NOT NULL,
    CONSTRAINT pk_booking_promotions PRIMARY KEY (booking_promotions_id),
    CONSTRAINT uk_booking_promotions_uuid UNIQUE (uuid),
    CONSTRAINT fk_booking_promotions_bookings_id FOREIGN KEY (bookings_id) REFERENCES bookings (bookings_id),
    CONSTRAINT fk_booking_promotions_promotion_id FOREIGN KEY (promotion_id) REFERENCES promotions (promotions_id)
);

CREATE INDEX idx_booking_promotions_bookings_id ON booking_promotions (bookings_id);
CREATE INDEX idx_booking_promotions_promotion_id ON booking_promotions (promotion_id);
