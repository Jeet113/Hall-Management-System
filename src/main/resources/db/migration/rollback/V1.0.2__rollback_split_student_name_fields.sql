-- Rollback Migration: Revert name field split
-- Version: V1.0.2
-- Emergency rollback script if needed

-- Step 1: Ensure the original name column exists and populate it
-- (only if it was accidentally dropped)
-- ALTER TABLE students ADD COLUMN name VARCHAR(255) NULL;

-- Step 2: Populate the old name field with concatenated new fields
use hall_management;
UPDATE students 
SET name = CASE 
    WHEN middle_name IS NOT NULL AND middle_name != '' 
    THEN CONCAT(first_name, ' ', middle_name, ' ', last_name)
    ELSE CONCAT(first_name, ' ', last_name)
END
WHERE (name IS NULL OR name = '') AND first_name IS NOT NULL AND last_name IS NOT NULL;

SELECT * from students;

-- Step 2.1: Verify that all students have proper first_name and last_name
SELECT 
    student_id,
    name as original_name,
    first_name,
    middle_name,
    last_name,
    CASE 
        WHEN middle_name IS NOT NULL AND middle_name != '' 
        THEN CONCAT(first_name, ' ', middle_name, ' ', last_name)
        ELSE CONCAT(first_name, ' ', last_name)
    END as reconstructed_name
FROM students 
WHERE first_name IS NOT NULL AND last_name IS NOT NULL;

-- Step 2.2: Check for any students without proper name division
SELECT 
    student_id,
    name,
    first_name,
    middle_name, 
    last_name
FROM students 
WHERE first_name IS NULL OR last_name IS NULL OR first_name = '' OR last_name = '';

-- Step 2.3: If migration was successful, drop the old name column
-- WARNING: Only run this after confirming all data is properly migrated
-- IMPORTANT: You must first run the name splitting script (V1.0.1 or simple_name_split.sql)
-- ALTER TABLE students DROP COLUMN name;  -- COMMENTED OUT FOR SAFETY

-- Step 2.4: Verify the final structure
DESCRIBE students;

-- Step 3: Make name column NOT NULL again (if needed for rollback)
-- ALTER TABLE students MODIFY COLUMN name VARCHAR(255) NOT NULL;

-- Step 4: Drop the new name columns (only in complete rollback scenario)
-- ALTER TABLE students 
-- DROP COLUMN first_name,
-- DROP COLUMN middle_name,  
-- DROP COLUMN last_name;

-- Step 5: Drop constraints and indexes (if rolling back completely)
-- DROP INDEX IF EXISTS idx_students_first_name;
-- DROP INDEX IF EXISTS idx_students_last_name;  
-- DROP INDEX IF EXISTS idx_students_full_name;

-- Step 6: Drop the view
-- DROP VIEW IF EXISTS student_names_legacy;

-- Note: This rollback script should be tested thoroughly before production use