-- V11: Cho phep lien ket tai khoan Apple

ALTER TABLE user_social_accounts DROP CONSTRAINT ck_user_social_accounts_provider;
ALTER TABLE user_social_accounts
    ADD CONSTRAINT ck_user_social_accounts_provider CHECK (provider IN ('GOOGLE', 'FACEBOOK', 'APPLE'));
