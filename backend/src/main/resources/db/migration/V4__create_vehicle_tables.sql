-- V4: So do ghe, xe va ghe

CREATE SEQUENCE seat_layout_templates_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE seat_layout_templates (
    seat_layout_templates_id BIGINT NOT NULL,
    code                     VARCHAR(255),
    name                     VARCHAR(255),
    total_seats              INTEGER,
    floor_count              INTEGER,
    CONSTRAINT pk_seat_layout_templates PRIMARY KEY (seat_layout_templates_id)
);

CREATE SEQUENCE seats_templates_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE seats_templates (
    seats_templates_id       BIGINT NOT NULL,
    seat_number              VARCHAR(255),
    seat_type                VARCHAR(255),
    floor_number             INTEGER,
    row_number               INTEGER,
    column_number            INTEGER,
    price_multiplier         NUMERIC(38,2),
    is_available             BOOLEAN,
    seat_layout_templates_id BIGINT NOT NULL,
    CONSTRAINT pk_seats_templates PRIMARY KEY (seats_templates_id),
    CONSTRAINT fk_seats_templates_seat_layout_templates_id FOREIGN KEY (seat_layout_templates_id) REFERENCES seat_layout_templates (seat_layout_templates_id)
);

CREATE INDEX idx_seats_templates_seat_layout_templates_id ON seats_templates (seat_layout_templates_id);

CREATE SEQUENCE vehicles_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE vehicles (
    vehicles_id      BIGINT NOT NULL,
    plate_number     VARCHAR(20),
    vehicle_type     VARCHAR(50),
    brand            VARCHAR(100),
    model            VARCHAR(100),
    manufacture_year INTEGER,
    total_seats      INTEGER,
    floor_count      INTEGER,
    amenities        JSONB,
    seat_map_config  JSONB,
    active           BOOLEAN,
    operators_id     BIGINT,
    created_at       TIMESTAMPTZ NOT NULL,
    updated_at       TIMESTAMPTZ NOT NULL,
    version          INTEGER NOT NULL,
    uuid             UUID NOT NULL,
    is_deleted       BOOLEAN NOT NULL,
    CONSTRAINT pk_vehicles PRIMARY KEY (vehicles_id),
    CONSTRAINT uk_vehicles_uuid UNIQUE (uuid),
    CONSTRAINT fk_vehicles_operators_id FOREIGN KEY (operators_id) REFERENCES operators (operators_id)
);

CREATE INDEX idx_vehicles_operators_id ON vehicles (operators_id);

CREATE SEQUENCE seats_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE seats (
    seats_id         BIGINT NOT NULL,
    seat_number      VARCHAR(10) NOT NULL,
    seat_type        VARCHAR(50) NOT NULL,
    floor_number     INTEGER,
    row_number       INTEGER,
    column_number    INTEGER,
    price_multiplier NUMERIC(5,2),
    is_available     BOOLEAN,
    vehicles_id      BIGINT NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL,
    updated_at       TIMESTAMPTZ NOT NULL,
    version          INTEGER NOT NULL,
    uuid             UUID NOT NULL,
    is_deleted       BOOLEAN NOT NULL,
    CONSTRAINT pk_seats PRIMARY KEY (seats_id),
    CONSTRAINT uk_seats_uuid UNIQUE (uuid),
    CONSTRAINT fk_seats_vehicles_id FOREIGN KEY (vehicles_id) REFERENCES vehicles (vehicles_id)
);

CREATE INDEX idx_seats_vehicles_id ON seats (vehicles_id);
