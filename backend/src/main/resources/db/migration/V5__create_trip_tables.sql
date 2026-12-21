-- V5: Chuyen xe, phan cong tai xe va ghe theo chuyen

CREATE SEQUENCE trips_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE trips (
    trips_id        BIGINT NOT NULL,
    trip_code       VARCHAR(50),
    departure_time  TIMESTAMPTZ,
    arrival_time    TIMESTAMPTZ,
    base_price      NUMERIC(15,2),
    total_seats     INTEGER,
    available_seats INTEGER,
    status          VARCHAR(50),
    published       BOOLEAN,
    operators_id    BIGINT,
    routes_id       BIGINT,
    vehicles_id     BIGINT,
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL,
    version         INTEGER NOT NULL,
    uuid            UUID NOT NULL,
    is_deleted      BOOLEAN NOT NULL,
    CONSTRAINT pk_trips PRIMARY KEY (trips_id),
    CONSTRAINT uk_trips_uuid UNIQUE (uuid),
    CONSTRAINT fk_trips_operators_id FOREIGN KEY (operators_id) REFERENCES operators (operators_id),
    CONSTRAINT fk_trips_routes_id FOREIGN KEY (routes_id) REFERENCES routes (routes_id),
    CONSTRAINT fk_trips_vehicles_id FOREIGN KEY (vehicles_id) REFERENCES vehicles (vehicles_id),
    CONSTRAINT ck_trips_status CHECK (status IN ('SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'))
);

CREATE INDEX idx_trips_operators_id ON trips (operators_id);
CREATE INDEX idx_trips_routes_id ON trips (routes_id);
CREATE INDEX idx_trips_vehicles_id ON trips (vehicles_id);
CREATE INDEX idx_trips_status_departure_time ON trips (status, departure_time);

CREATE SEQUENCE trip_assignments_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE trip_assignments (
    trip_assignments_id BIGINT NOT NULL,
    assignment_status   VARCHAR(50),
    assigned_at         TIMESTAMPTZ,
    accepted_at         TIMESTAMPTZ,
    started_at          TIMESTAMPTZ,
    completed_at        TIMESTAMPTZ,
    notes               TEXT,
    trips_id            BIGINT NOT NULL,
    drivers_id          BIGINT NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL,
    updated_at          TIMESTAMPTZ NOT NULL,
    version             INTEGER NOT NULL,
    uuid                UUID NOT NULL,
    is_deleted          BOOLEAN NOT NULL,
    CONSTRAINT pk_trip_assignments PRIMARY KEY (trip_assignments_id),
    CONSTRAINT uk_trip_assignments_uuid UNIQUE (uuid),
    CONSTRAINT fk_trip_assignments_drivers_id FOREIGN KEY (drivers_id) REFERENCES drivers (drivers_id),
    CONSTRAINT fk_trip_assignments_trips_id FOREIGN KEY (trips_id) REFERENCES trips (trips_id)
);

CREATE INDEX idx_trip_assignments_drivers_id ON trip_assignments (drivers_id);
CREATE INDEX idx_trip_assignments_trips_id ON trip_assignments (trips_id);

CREATE SEQUENCE seat_instances_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE seat_instances (
    seat_instances_id BIGINT NOT NULL,
    seat_number       VARCHAR(10),
    status            VARCHAR(50),
    held_until        TIMESTAMPTZ,
    price             NUMERIC(15,2),
    trips_id          BIGINT,
    seats_id          BIGINT,
    bookings_id       BIGINT,
    user_id           BIGINT,
    created_at        TIMESTAMPTZ NOT NULL,
    updated_at        TIMESTAMPTZ NOT NULL,
    version           INTEGER NOT NULL,
    uuid              UUID NOT NULL,
    is_deleted        BOOLEAN NOT NULL,
    CONSTRAINT pk_seat_instances PRIMARY KEY (seat_instances_id),
    CONSTRAINT uk_seat_instances_uuid UNIQUE (uuid),
    CONSTRAINT fk_seat_instances_seats_id FOREIGN KEY (seats_id) REFERENCES seats (seats_id),
    CONSTRAINT fk_seat_instances_trips_id FOREIGN KEY (trips_id) REFERENCES trips (trips_id),
    CONSTRAINT fk_seat_instances_user_id FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT ck_seat_instances_status CHECK (status IN ('AVAILABLE', 'HELD', 'BOOKED', 'DISABLED'))
);

CREATE INDEX idx_seat_instances_bookings_id ON seat_instances (bookings_id);
CREATE INDEX idx_seat_instances_seats_id ON seat_instances (seats_id);
CREATE INDEX idx_seat_instances_trips_id ON seat_instances (trips_id);
CREATE INDEX idx_seat_instances_user_id ON seat_instances (user_id);
CREATE INDEX idx_seat_instances_status_held_until ON seat_instances (status, held_until);
