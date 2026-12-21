-- V2: Nha xe va tai xe

CREATE SEQUENCE operators_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE operators (
    operators_id        BIGINT NOT NULL,
    name                VARCHAR(255),
    slug                VARCHAR(255),
    business_license    VARCHAR(100),
    tax_code            VARCHAR(50),
    address             TEXT,
    city                VARCHAR(100),
    state               VARCHAR(100),
    country             VARCHAR(100),
    postal_code         VARCHAR(20),
    phone               VARCHAR(20),
    email               VARCHAR(255),
    logo_url            VARCHAR(500),
    description         TEXT,
    rating              NUMERIC(3,2),
    total_reviews       INTEGER,
    total_trips         INTEGER,
    verification_status VARCHAR(50),
    is_active           BOOLEAN,
    user_id             BIGINT,
    created_at          TIMESTAMPTZ NOT NULL,
    updated_at          TIMESTAMPTZ NOT NULL,
    version             INTEGER NOT NULL,
    uuid                UUID NOT NULL,
    is_deleted          BOOLEAN NOT NULL,
    CONSTRAINT pk_operators PRIMARY KEY (operators_id),
    CONSTRAINT uk_operators_user_id UNIQUE (user_id),
    CONSTRAINT uk_operators_uuid UNIQUE (uuid),
    CONSTRAINT fk_operators_user_id FOREIGN KEY (user_id) REFERENCES users (user_id)
);

CREATE SEQUENCE operator_settings_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE operator_settings (
    operator_settings_id      BIGINT NOT NULL,
    cancellation_hours_before INTEGER,
    refund_percentage         NUMERIC(5,2),
    booking_buffer_minutes    INTEGER,
    commission_percentage     NUMERIC(5,2),
    is_auto_confirm_booking   BOOLEAN,
    is_allow_seat_selection   BOOLEAN,
    operators_id              BIGINT NOT NULL,
    created_at                TIMESTAMPTZ NOT NULL,
    updated_at                TIMESTAMPTZ NOT NULL,
    version                   INTEGER NOT NULL,
    uuid                      UUID NOT NULL,
    is_deleted                BOOLEAN NOT NULL,
    CONSTRAINT pk_operator_settings PRIMARY KEY (operator_settings_id),
    CONSTRAINT uk_operator_settings_uuid UNIQUE (uuid),
    CONSTRAINT fk_operator_settings_operators_id FOREIGN KEY (operators_id) REFERENCES operators (operators_id)
);

CREATE INDEX idx_operator_settings_operators_id ON operator_settings (operators_id);

CREATE SEQUENCE drivers_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE drivers (
    drivers_id       BIGINT NOT NULL,
    full_name        VARCHAR(255) NOT NULL,
    phone            VARCHAR(20) NOT NULL,
    license_number   VARCHAR(50) NOT NULL,
    license_type     VARCHAR(50),
    license_expiry   TIMESTAMPTZ,
    id_card          VARCHAR(20),
    date_of_birth    TIMESTAMPTZ,
    address          TEXT,
    experience_years INTEGER,
    rating           NUMERIC(3,2),
    total_trips      INTEGER,
    is_verified      BOOLEAN,
    is_active        BOOLEAN,
    operators_id     BIGINT NOT NULL,
    user_id          BIGINT NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL,
    updated_at       TIMESTAMPTZ NOT NULL,
    version          INTEGER NOT NULL,
    uuid             UUID NOT NULL,
    is_deleted       BOOLEAN NOT NULL,
    CONSTRAINT pk_drivers PRIMARY KEY (drivers_id),
    CONSTRAINT uk_drivers_license_number UNIQUE (license_number),
    CONSTRAINT uk_drivers_uuid UNIQUE (uuid),
    CONSTRAINT fk_drivers_operators_id FOREIGN KEY (operators_id) REFERENCES operators (operators_id),
    CONSTRAINT fk_drivers_user_id FOREIGN KEY (user_id) REFERENCES users (user_id)
);

CREATE INDEX idx_drivers_operators_id ON drivers (operators_id);
CREATE INDEX idx_drivers_user_id ON drivers (user_id);
