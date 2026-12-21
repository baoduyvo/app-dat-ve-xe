-- V1: Xac thuc va phan quyen

CREATE SEQUENCE user_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE users (
    user_id           BIGINT NOT NULL,
    user_name         VARCHAR(50),
    email             VARCHAR(255) NOT NULL,
    phone_number      VARCHAR(255),
    password_hash     TEXT,
    full_name         VARCHAR(50),
    avatar_url        VARCHAR(255),
    is_email_verified BOOLEAN,
    is_phone_verified BOOLEAN,
    is_active         BOOLEAN,
    last_login        TIMESTAMPTZ,
    created_at        TIMESTAMPTZ NOT NULL,
    updated_at        TIMESTAMPTZ NOT NULL,
    version           INTEGER NOT NULL,
    uuid              UUID NOT NULL,
    is_deleted        BOOLEAN NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (user_id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT uk_users_phone_number UNIQUE (phone_number),
    CONSTRAINT uk_users_uuid UNIQUE (uuid)
);

CREATE SEQUENCE role_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE roles (
    role_id     BIGINT NOT NULL,
    role_name   VARCHAR(255) NOT NULL,
    description VARCHAR(50) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL,
    version     INTEGER NOT NULL,
    uuid        UUID NOT NULL,
    is_deleted  BOOLEAN NOT NULL,
    CONSTRAINT pk_roles PRIMARY KEY (role_id),
    CONSTRAINT uk_roles_role_name UNIQUE (role_name),
    CONSTRAINT uk_roles_uuid UNIQUE (uuid)
);

CREATE SEQUENCE permission_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE permissions (
    permission_id BIGINT NOT NULL,
    code          VARCHAR(255) NOT NULL,
    action        VARCHAR(255) NOT NULL,
    resource      VARCHAR(255) NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL,
    updated_at    TIMESTAMPTZ NOT NULL,
    version       INTEGER NOT NULL,
    uuid          UUID NOT NULL,
    is_deleted    BOOLEAN NOT NULL,
    CONSTRAINT pk_permissions PRIMARY KEY (permission_id),
    CONSTRAINT uk_permissions_code UNIQUE (code),
    CONSTRAINT uk_permissions_uuid UNIQUE (uuid),
    CONSTRAINT ck_permissions_action CHECK (action IN ('CREATE', 'READ', 'UPDATE', 'DELETE')),
    CONSTRAINT ck_permissions_resource CHECK (resource IN ('USER', 'SYSTEM', 'ROLE', 'PERMISSION', 'DASHBOARD', 'KIOSK', 'PAYMENT', 'COUPON', 'INQUIRY', 'NOTIFICATION'))
);

CREATE TABLE role_permissions (
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    CONSTRAINT pk_role_permissions PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permissions_permission_id FOREIGN KEY (permission_id) REFERENCES permissions (permission_id),
    CONSTRAINT fk_role_permissions_role_id FOREIGN KEY (role_id) REFERENCES roles (role_id)
);

CREATE INDEX idx_role_permissions_permission_id ON role_permissions (permission_id);

CREATE SEQUENCE user_role_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE user_roles (
    user_roles_id BIGINT NOT NULL,
    assigned_at   TIMESTAMPTZ NOT NULL,
    user_id       BIGINT NOT NULL,
    assigned_by   BIGINT,
    role_id       BIGINT NOT NULL,
    CONSTRAINT pk_user_roles PRIMARY KEY (user_roles_id),
    CONSTRAINT fk_user_roles_assigned_by FOREIGN KEY (assigned_by) REFERENCES users (user_id),
    CONSTRAINT fk_user_roles_role_id FOREIGN KEY (role_id) REFERENCES roles (role_id),
    CONSTRAINT fk_user_roles_user_id FOREIGN KEY (user_id) REFERENCES users (user_id)
);

CREATE INDEX idx_user_roles_assigned_by ON user_roles (assigned_by);
CREATE INDEX idx_user_roles_role_id ON user_roles (role_id);
CREATE INDEX idx_user_roles_user_id ON user_roles (user_id);

CREATE SEQUENCE token_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE tokens (
    token_id    BIGINT NOT NULL,
    token_value VARCHAR(255) NOT NULL,
    token_type  VARCHAR(255) NOT NULL,
    expires_at  TIMESTAMPTZ NOT NULL,
    is_revoked  BOOLEAN NOT NULL,
    user_id     BIGINT NOT NULL,
    metadata    VARCHAR(255),
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL,
    version     INTEGER NOT NULL,
    uuid        UUID NOT NULL,
    is_deleted  BOOLEAN NOT NULL,
    CONSTRAINT pk_tokens PRIMARY KEY (token_id),
    CONSTRAINT uk_tokens_token_value UNIQUE (token_value),
    CONSTRAINT uk_tokens_uuid UNIQUE (uuid),
    CONSTRAINT fk_tokens_user_id FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT ck_tokens_token_type CHECK (token_type IN ('REFRESH_TOKEN', 'PASSWORD_RESET_OTP', 'PASSWORD_RESET_TOKEN', 'EMAIL_VERIFICATION', 'EMAIL_CHANGE', 'PHONE_CHANGE'))
);

CREATE INDEX idx_tokens_user_id ON tokens (user_id);

CREATE SEQUENCE user_social_account_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE user_social_accounts (
    user_social_account_id BIGINT NOT NULL,
    user_id                BIGINT NOT NULL,
    provider               VARCHAR(20) NOT NULL,
    provider_user_id       VARCHAR(255) NOT NULL,
    access_token           TEXT,
    refresh_token          TEXT,
    expires_at             TIMESTAMPTZ,
    created_at             TIMESTAMPTZ NOT NULL,
    updated_at             TIMESTAMPTZ NOT NULL,
    version                INTEGER NOT NULL,
    uuid                   UUID NOT NULL,
    is_deleted             BOOLEAN NOT NULL,
    CONSTRAINT pk_user_social_accounts PRIMARY KEY (user_social_account_id),
    CONSTRAINT uk_user_social_accounts_provider_provider_user_id UNIQUE (provider, provider_user_id),
    CONSTRAINT uk_user_social_accounts_uuid UNIQUE (uuid),
    CONSTRAINT fk_user_social_accounts_user_id FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT ck_user_social_accounts_provider CHECK (provider IN ('GOOGLE', 'FACEBOOK'))
);

CREATE INDEX idx_user_social_accounts_user_id ON user_social_accounts (user_id);
