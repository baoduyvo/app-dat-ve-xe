-- V9: Thong bao, nhat ky va cau hinh he thong

CREATE SEQUENCE notifications_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE notifications (
    notifications_id BIGINT NOT NULL,
    type             VARCHAR(50) NOT NULL,
    title            VARCHAR(255) NOT NULL,
    message          TEXT NOT NULL,
    data             JSONB,
    is_read          BOOLEAN,
    send_at          TIMESTAMPTZ,
    read_at          TIMESTAMPTZ,
    user_id          BIGINT NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL,
    updated_at       TIMESTAMPTZ NOT NULL,
    version          INTEGER NOT NULL,
    uuid             UUID NOT NULL,
    is_deleted       BOOLEAN NOT NULL,
    CONSTRAINT pk_notifications PRIMARY KEY (notifications_id),
    CONSTRAINT uk_notifications_uuid UNIQUE (uuid),
    CONSTRAINT fk_notifications_user_id FOREIGN KEY (user_id) REFERENCES users (user_id)
);

CREATE INDEX idx_notifications_user_id ON notifications (user_id);

CREATE SEQUENCE notification_templates_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE notification_templates (
    notification_templates_id BIGINT NOT NULL,
    code                      VARCHAR(50) NOT NULL,
    type                      VARCHAR(50) NOT NULL,
    subject                   VARCHAR(255),
    body                      TEXT NOT NULL,
    variables                 JSONB,
    active                    BOOLEAN,
    created_at                TIMESTAMPTZ NOT NULL,
    updated_at                TIMESTAMPTZ NOT NULL,
    version                   INTEGER NOT NULL,
    uuid                      UUID NOT NULL,
    is_deleted                BOOLEAN NOT NULL,
    CONSTRAINT pk_notification_templates PRIMARY KEY (notification_templates_id),
    CONSTRAINT uk_notification_templates_code UNIQUE (code),
    CONSTRAINT uk_notification_templates_uuid UNIQUE (uuid)
);

CREATE SEQUENCE audit_logs_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE audit_logs (
    audit_logs_id BIGINT NOT NULL,
    entity_type   VARCHAR(50) NOT NULL,
    entity_id     BIGINT NOT NULL,
    action        VARCHAR(100) NOT NULL,
    old_value     JSONB,
    new_value     JSONB,
    ip_address    VARCHAR(45),
    user_agent    VARCHAR(255),
    user_id       BIGINT NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL,
    updated_at    TIMESTAMPTZ NOT NULL,
    version       INTEGER NOT NULL,
    uuid          UUID NOT NULL,
    is_deleted    BOOLEAN NOT NULL,
    CONSTRAINT pk_audit_logs PRIMARY KEY (audit_logs_id),
    CONSTRAINT uk_audit_logs_uuid UNIQUE (uuid),
    CONSTRAINT fk_audit_logs_user_id FOREIGN KEY (user_id) REFERENCES users (user_id)
);

CREATE INDEX idx_audit_logs_user_id ON audit_logs (user_id);

CREATE SEQUENCE system_settings_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE system_settings (
    system_settings_id BIGINT NOT NULL,
    key                VARCHAR(100) NOT NULL,
    value              TEXT NOT NULL,
    data_type          VARCHAR(50),
    description        TEXT,
    user_id            BIGINT NOT NULL,
    created_at         TIMESTAMPTZ NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL,
    version            INTEGER NOT NULL,
    uuid               UUID NOT NULL,
    is_deleted         BOOLEAN NOT NULL,
    CONSTRAINT pk_system_settings PRIMARY KEY (system_settings_id),
    CONSTRAINT uk_system_settings_uuid UNIQUE (uuid),
    CONSTRAINT fk_system_settings_user_id FOREIGN KEY (user_id) REFERENCES users (user_id)
);

CREATE INDEX idx_system_settings_user_id ON system_settings (user_id);
