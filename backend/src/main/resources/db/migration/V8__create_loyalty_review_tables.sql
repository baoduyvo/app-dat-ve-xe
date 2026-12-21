-- V8: Khach hang than thiet va danh gia

CREATE SEQUENCE loyalty_tiers_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE loyalty_tiers (
    loyalty_tiers_id    BIGINT NOT NULL,
    name                VARCHAR(255) NOT NULL,
    min_points          INTEGER NOT NULL,
    max_points          INTEGER,
    discount_percentage NUMERIC(5,2),
    benefits            JSONB,
    created_at          TIMESTAMPTZ NOT NULL,
    updated_at          TIMESTAMPTZ NOT NULL,
    version             INTEGER NOT NULL,
    uuid                UUID NOT NULL,
    is_deleted          BOOLEAN NOT NULL,
    CONSTRAINT pk_loyalty_tiers PRIMARY KEY (loyalty_tiers_id),
    CONSTRAINT uk_loyalty_tiers_uuid UNIQUE (uuid)
);

CREATE SEQUENCE user_loyalty_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE user_loyalty (
    user_loyalty_id  BIGINT NOT NULL,
    current_points   INTEGER,
    lifetime_points  INTEGER,
    total_spent      NUMERIC(15,2),
    total_trips      INTEGER,
    user_id          BIGINT NOT NULL,
    loyalty_tiers_id BIGINT NOT NULL,
    CONSTRAINT pk_user_loyalty PRIMARY KEY (user_loyalty_id),
    CONSTRAINT fk_user_loyalty_loyalty_tiers_id FOREIGN KEY (loyalty_tiers_id) REFERENCES loyalty_tiers (loyalty_tiers_id),
    CONSTRAINT fk_user_loyalty_user_id FOREIGN KEY (user_id) REFERENCES users (user_id)
);

CREATE INDEX idx_user_loyalty_loyalty_tiers_id ON user_loyalty (loyalty_tiers_id);
CREATE INDEX idx_user_loyalty_user_id ON user_loyalty (user_id);

CREATE SEQUENCE reviews_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE reviews (
    reviews_id        BIGINT NOT NULL,
    rating_overall    INTEGER NOT NULL,
    rating_driver     INTEGER,
    rating_vehicle    INTEGER,
    rating_service    INTEGER,
    comment           TEXT,
    images            JSONB,
    verified_purchase BOOLEAN,
    visible           BOOLEAN,
    helpful_count     INTEGER,
    operators_id      BIGINT NOT NULL,
    trips_id          BIGINT NOT NULL,
    bookings_id       BIGINT NOT NULL,
    user_id           BIGINT NOT NULL,
    created_at        TIMESTAMPTZ NOT NULL,
    updated_at        TIMESTAMPTZ NOT NULL,
    version           INTEGER NOT NULL,
    uuid              UUID NOT NULL,
    is_deleted        BOOLEAN NOT NULL,
    CONSTRAINT pk_reviews PRIMARY KEY (reviews_id),
    CONSTRAINT uk_reviews_uuid UNIQUE (uuid),
    CONSTRAINT fk_reviews_bookings_id FOREIGN KEY (bookings_id) REFERENCES bookings (bookings_id),
    CONSTRAINT fk_reviews_operators_id FOREIGN KEY (operators_id) REFERENCES operators (operators_id),
    CONSTRAINT fk_reviews_trips_id FOREIGN KEY (trips_id) REFERENCES trips (trips_id),
    CONSTRAINT fk_reviews_user_id FOREIGN KEY (user_id) REFERENCES users (user_id)
);

CREATE INDEX idx_reviews_bookings_id ON reviews (bookings_id);
CREATE INDEX idx_reviews_operators_id ON reviews (operators_id);
CREATE INDEX idx_reviews_trips_id ON reviews (trips_id);
CREATE INDEX idx_reviews_user_id ON reviews (user_id);
