-- V3: Tuyen duong, diem don va diem tra

CREATE SEQUENCE routes_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE routes (
    routes_id                  BIGINT NOT NULL,
    name                       VARCHAR(255),
    from_province              VARCHAR(100),
    from_city                  VARCHAR(100),
    to_province                VARCHAR(100),
    to_city                    VARCHAR(100),
    distance_km                NUMERIC(8,2),
    estimated_duration_minutes INTEGER,
    is_popular                 BOOLEAN,
    is_active                  BOOLEAN,
    drivers_id                 BIGINT,
    created_at                 TIMESTAMPTZ NOT NULL,
    updated_at                 TIMESTAMPTZ NOT NULL,
    version                    INTEGER NOT NULL,
    uuid                       UUID NOT NULL,
    is_deleted                 BOOLEAN NOT NULL,
    CONSTRAINT pk_routes PRIMARY KEY (routes_id),
    CONSTRAINT uk_routes_uuid UNIQUE (uuid),
    CONSTRAINT fk_routes_drivers_id FOREIGN KEY (drivers_id) REFERENCES drivers (drivers_id)
);

CREATE INDEX idx_routes_drivers_id ON routes (drivers_id);

CREATE SEQUENCE pickup_points_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE pickup_points (
    pickup_points_id BIGINT NOT NULL,
    location_name    VARCHAR(255),
    address          TEXT,
    latitude         NUMERIC(10,8),
    longitude        NUMERIC(11,8),
    display_order    INTEGER,
    is_active        BOOLEAN,
    routes_id        BIGINT NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL,
    updated_at       TIMESTAMPTZ NOT NULL,
    version          INTEGER NOT NULL,
    uuid             UUID NOT NULL,
    is_deleted       BOOLEAN NOT NULL,
    CONSTRAINT pk_pickup_points PRIMARY KEY (pickup_points_id),
    CONSTRAINT uk_pickup_points_uuid UNIQUE (uuid),
    CONSTRAINT fk_pickup_points_routes_id FOREIGN KEY (routes_id) REFERENCES routes (routes_id)
);

CREATE INDEX idx_pickup_points_routes_id ON pickup_points (routes_id);

CREATE SEQUENCE dropoff_points_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE dropoff_points (
    dropoff_points_id BIGINT NOT NULL,
    location_name     VARCHAR(255),
    address           TEXT,
    latitude          NUMERIC(10,8),
    longitude         NUMERIC(11,8),
    display_order     INTEGER,
    is_active         BOOLEAN,
    routes_id         BIGINT NOT NULL,
    created_at        TIMESTAMPTZ NOT NULL,
    updated_at        TIMESTAMPTZ NOT NULL,
    version           INTEGER NOT NULL,
    uuid              UUID NOT NULL,
    is_deleted        BOOLEAN NOT NULL,
    CONSTRAINT pk_dropoff_points PRIMARY KEY (dropoff_points_id),
    CONSTRAINT uk_dropoff_points_uuid UNIQUE (uuid),
    CONSTRAINT fk_dropoff_points_routes_id FOREIGN KEY (routes_id) REFERENCES routes (routes_id)
);

CREATE INDEX idx_dropoff_points_routes_id ON dropoff_points (routes_id);
