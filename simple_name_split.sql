-- Simple Name Division Script
-- Run this to split existing names into first_name, middle_name, last_name
-- This script works without complex functions

use hall_management;

-- Step 1: Add the new columns if they don't exist
ALTER TABLE students 
ADD COLUMN IF NOT EXISTS first_name VARCHAR(100) NULL,
ADD COLUMN IF NOT EXISTS middle_name VARCHAR(100) NULL,
ADD COLUMN IF NOT EXISTS last_name VARCHAR(100) NULL;

-- Step 2: Split names using simple logic for different patterns

-- Handle single names (e.g., "John" -> first_name: "John", last_name: "")
UPDATE students 
SET first_name = TRIM(name),
    middle_name = NULL,
    last_name = ''
WHERE name IS NOT NULL 
  AND name NOT LIKE '% %'  -- No spaces = single name
  AND (first_name IS NULL OR first_name = '');

-- Handle two names (e.g., "John Doe" -> first_name: "John", last_name: "Doe") 
UPDATE students 
SET first_name = TRIM(SUBSTRING_INDEX(name, ' ', 1)),
    middle_name = NULL,
    last_name = TRIM(SUBSTRING_INDEX(name, ' ', -1))
WHERE name IS NOT NULL 
  AND (LENGTH(name) - LENGTH(REPLACE(name, ' ', ''))) = 1  -- Exactly 1 space = 2 names
  AND (first_name IS NULL OR first_name = '');

-- Handle three names (e.g., "John Michael Doe" -> first_name: "John", middle_name: "Michael", last_name: "Doe")
UPDATE students 
SET first_name = TRIM(SUBSTRING_INDEX(name, ' ', 1)),
    middle_name = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(name, ' ', 2), ' ', -1)),
    last_name = TRIM(SUBSTRING_INDEX(name, ' ', -1))
WHERE name IS NOT NULL 
  AND (LENGTH(name) - LENGTH(REPLACE(name, ' ', ''))) = 2  -- Exactly 2 spaces = 3 names
  AND (first_name IS NULL OR first_name = '');

-- Handle four or more names (e.g., "Mary Jane Watson Smith" -> first_name: "Mary", middle_name: "Jane Watson", last_name: "Smith")
UPDATE students 
SET first_name = TRIM(SUBSTRING_INDEX(name, ' ', 1)),
    middle_name = TRIM(SUBSTRING(name, 
                       LENGTH(SUBSTRING_INDEX(name, ' ', 1)) + 2, 
                       LENGTH(name) - LENGTH(SUBSTRING_INDEX(name, ' ', 1)) - LENGTH(SUBSTRING_INDEX(name, ' ', -1)) - 2)),
    last_name = TRIM(SUBSTRING_INDEX(name, ' ', -1))
WHERE name IS NOT NULL 
  AND (LENGTH(name) - LENGTH(REPLACE(name, ' ', ''))) >= 3  -- 3 or more spaces = 4+ names
  AND (first_name IS NULL OR first_name = '');

-- Step 3: Fix any empty last names (set to 'Unknown' for single names)
UPDATE students 
SET last_name = 'Unknown'
WHERE first_name IS NOT NULL 
  AND (last_name IS NULL OR last_name = '');

-- Step 4: Check the results
SELECT 
    'Name Division Results:' as status;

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
WHERE name IS NOT NULL
ORDER BY student_id
LIMIT 20;

-- Step 5: Check for any records that weren't processed
SELECT 
    'Records not processed:' as warning;

SELECT 
    student_id,
    name,
    first_name,
    middle_name,
    last_name
FROM students 
WHERE name IS NOT NULL 
  AND (first_name IS NULL OR first_name = '');

-- Step 6: Summary statistics
SELECT 
    'Summary:' as summary,
    COUNT(*) as total_students,
    COUNT(CASE WHEN first_name IS NOT NULL AND first_name != '' THEN 1 END) as students_with_first_name,
    COUNT(CASE WHEN last_name IS NOT NULL AND last_name != '' THEN 1 END) as students_with_last_name,
    COUNT(CASE WHEN middle_name IS NOT NULL AND middle_name != '' THEN 1 END) as students_with_middle_name
FROM students;