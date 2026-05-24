-- Migration: Drop old name column after successful split
-- Version: V1.0.3
-- Run this ONLY after verifying V1.0.1 migration was successful

use hall_management;

-- Step 1: Verify all students have proper name division
SELECT 'Checking name division status...' as status;

SELECT 
    COUNT(*) as total_students,
    COUNT(CASE WHEN first_name IS NOT NULL AND first_name != '' THEN 1 END) as has_first_name,
    COUNT(CASE WHEN last_name IS NOT NULL AND last_name != '' THEN 1 END) as has_last_name,
    COUNT(CASE WHEN first_name IS NULL OR first_name = '' OR last_name IS NULL OR last_name = '' THEN 1 END) as incomplete_names
FROM students;

-- Step 2: Show any problematic records that need manual attention
SELECT 
    'Records with incomplete name division:' as warning;
    
SELECT 
    student_id,
    name as original_name,
    first_name,
    middle_name,
    last_name
FROM students 
WHERE first_name IS NULL OR first_name = '' OR last_name IS NULL OR last_name = ''
LIMIT 10;

-- Step 3: Compare original names with reconstructed names to verify accuracy
SELECT 'Sample comparison of original vs reconstructed names:' as comparison;

SELECT 
    student_id,
    name as original_name,
    CASE 
        WHEN middle_name IS NOT NULL AND middle_name != '' 
        THEN CONCAT(first_name, ' ', middle_name, ' ', last_name)
        ELSE CONCAT(first_name, ' ', last_name)
    END as reconstructed_name,
    CASE 
        WHEN name = CASE 
            WHEN middle_name IS NOT NULL AND middle_name != '' 
            THEN CONCAT(first_name, ' ', middle_name, ' ', last_name)
            ELSE CONCAT(first_name, ' ', last_name)
        END THEN 'MATCH'
        ELSE 'DIFFERENT'
    END as match_status
FROM students 
WHERE name IS NOT NULL
LIMIT 20;

-- Step 4: Create a backup of the name data before dropping (optional safety measure)
CREATE TABLE students_name_backup AS 
SELECT student_id, name, NOW() as backup_date 
FROM students 
WHERE name IS NOT NULL;

SELECT 'Created backup table students_name_backup' as backup_status;

-- Step 5: FINAL STEP - Drop the old name column
-- UNCOMMENT THE FOLLOWING LINE ONLY AFTER VERIFYING ABOVE QUERIES SHOW GOOD RESULTS
ALTER TABLE students DROP COLUMN name;

-- Step 6: Verify final table structure
-- UNCOMMENT AFTER DROPPING THE COLUMN
-- DESCRIBE students;

-- Step 7: Final verification query
-- UNCOMMENT AFTER DROPPING THE COLUMN
-- SELECT 
--     student_id,
--     first_name,
--     middle_name,
--     last_name,
--     CASE 
--         WHEN middle_name IS NOT NULL AND middle_name != '' 
--         THEN CONCAT(first_name, ' ', middle_name, ' ', last_name)
--         ELSE CONCAT(first_name, ' ', last_name)
--     END as full_name
-- FROM students 
-- LIMIT 10;
SELECT * from students;

SELECT 'Migration script completed. Review results above before uncommenting final steps.' as final_message;