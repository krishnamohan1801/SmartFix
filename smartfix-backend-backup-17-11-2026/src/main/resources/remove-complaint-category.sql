-- Safe migration: removes the redundant complaints.category column.
-- Run once against the SmartFix database. Existing complaint rows remain intact.
ALTER TABLE complaints DROP COLUMN category;
DESCRIBE complaints;