-- V12: Dem so lan nhap ma, va cho phep hai nguoi co cung ma 6 so

ALTER TABLE tokens ADD COLUMN attempts INTEGER NOT NULL DEFAULT 0;

-- Ma 6 so gio luon di kem email nen duoc phep trung; token dang UUID van phai duy nhat
ALTER TABLE tokens DROP CONSTRAINT uk_tokens_token_value;
CREATE UNIQUE INDEX uk_tokens_token_value ON tokens (token_value)
    WHERE token_type IN ('REFRESH_TOKEN', 'PASSWORD_RESET_TOKEN');
CREATE INDEX idx_tokens_token_value ON tokens (token_value);
