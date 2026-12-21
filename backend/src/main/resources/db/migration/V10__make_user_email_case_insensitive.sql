-- V10: Email khong phan biet chu hoa, chu thuong (A@x.com va a@x.com la mot)

-- Dung lai neu da co nhieu tai khoan trung email, de nguoi quan tri tu xu ly truoc
DO $$
DECLARE
    duplicated INTEGER;
BEGIN
    SELECT COUNT(*) INTO duplicated
    FROM (SELECT 1 FROM users GROUP BY LOWER(TRIM(email)) HAVING COUNT(*) > 1) d;

    IF duplicated > 0 THEN
        RAISE EXCEPTION 'Co % email bi trung khi khong phan biet hoa thuong, can gop tai khoan truoc', duplicated;
    END IF;
END $$;

UPDATE users SET email = LOWER(TRIM(email)) WHERE email <> LOWER(TRIM(email));

ALTER TABLE users DROP CONSTRAINT uk_users_email;
CREATE UNIQUE INDEX uk_users_email_lower ON users (LOWER(email));
