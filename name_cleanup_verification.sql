-- Quick verification and cleanup script
-- Run this manually to check name division and drop old column

use hall_management;

-- 1. Check current table structure
DESCRIBE students;

-- 2. Check name division status
SELECT 
    'Name Division Status' as check_type,
    COUNT(*) as total_students,
    COUNT(CASE WHEN first_name IS NOT NULL AND first_name != '' THEN 1 END) as has_first_name,
    COUNT(CASE WHEN last_name IS NOT NULL AND last_name != '' THEN 1 END) as has_last_name,
    COUNT(CASE WHEN first_name IS NULL OR first_name = '' OR last_name IS NULL OR last_name = '' THEN 1 END) as incomplete_records
FROM students;

-- 3. Show sample of divided names
SELECT 
    student_id,
    first_name,
    middle_name,
    last_name,
    CASE 
        WHEN middle_name IS NOT NULL AND middle_name != '' 
        THEN CONCAT(first_name, ' ', middle_name, ' ', last_name)
        ELSE CONCAT(first_name, ' ', last_name)
    END as full_name_reconstructed
FROM students 
LIMIT 10;

-- 4. Check if old name column still exists and compare with new format
SELECT 
    student_id,
    name as old_name_field,
    first_name,
    middle_name,
    last_name
FROM students 
WHERE name IS NOT NULL
LIMIT 10;

-- 5. If everything looks good, drop the old name column
-- UNCOMMENT THE NEXT LINE TO DROP THE OLD COLUMN:
-- ALTER TABLE students DROP COLUMN name;

-- 6. Verify final structure (run after dropping column)
-- DESCRIBE students;