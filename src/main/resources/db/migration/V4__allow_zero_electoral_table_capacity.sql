ALTER TABLE electoral_table
    DROP CONSTRAINT IF EXISTS chk_table_capacity;

UPDATE electoral_table table_record
SET capacity = GREATEST(
    table_record.capacity - (
        SELECT COUNT(*)
        FROM electoral_registration registration
        WHERE registration.electoral_table_id = table_record.id
    ),
    0
)
WHERE EXISTS (
    SELECT 1
    FROM electoral_registration registration
    WHERE registration.electoral_table_id = table_record.id
);

ALTER TABLE electoral_table
    ADD CONSTRAINT chk_table_capacity CHECK (capacity >= 0);
