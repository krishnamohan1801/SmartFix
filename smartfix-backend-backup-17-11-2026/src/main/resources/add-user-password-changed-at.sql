-- Add server-side password-change revocation tracking without modifying existing user records.
-- Backup the smartfix_db.users table before running this migration.
ALTER TABLE users
    ADD COLUMN password_changed_at TIMESTAMP NULL AFTER created_at;
