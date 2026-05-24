-- Migration: Split student name into firstName, middleName, lastName
-- Version: V1.0.1
-- Safe migration with backward compatibility

-- Step 1: Add new columns (nullable initially for safe migration)
ALTER TABLE students 
ADD COLUMN first_name VARCHAR(100) NULL,
ADD COLUMN middle_name VARCHAR(100) NULL,
ADD COLUMN last_name VARCHAR(100) NULL;

-- Step 2: Create a function to split names intelligently
DELIMITER //
CREATE FUNCTION split_student_name(full_name VARCHAR(255), part_index INT)
RETURNS VARCHAR(100)
READS SQL DATA
DETERMINISTIC
BEGIN
    DECLARE name_parts INT DEFAULT 0;
    DECLARE first_part VARCHAR(100) DEFAULT '';
    DECLARE middle_part VARCHAR(100) DEFAULT '';
    DECLARE last_part VARCHAR(100) DEFAULT '';
    DECLARE trimmed_name VARCHAR(255) DEFAULT '';
    
    -- Clean and trim the input name
    SET trimmed_name = TRIM(REGEXP_REPLACE(full_name, '\\s+', ' '));
    
    -- Count the number of name parts
    SET name_parts = (LENGTH(trimmed_name) - LENGTH(REPLACE(trimmed_name, ' ', '')) + 1);
    
    -- Split based on number of parts
    CASE 
        WHEN name_parts = 1 THEN
            -- Single name: treat as first name
            SET first_part = trimmed_name;
            SET middle_part = NULL;
            SET last_part = NULL;
        WHEN name_parts = 2 THEN
            -- Two parts: first and last name
            SET first_part = SUBSTRING_INDEX(trimmed_name, ' ', 1);
            SET middle_part = NULL;
            SET last_part = SUBSTRING_INDEX(trimmed_name, ' ', -1);
        WHEN name_parts = 3 THEN
            -- Three parts: first, middle, last
            SET first_part = SUBSTRING_INDEX(trimmed_name, ' ', 1);
            SET middle_part = SUBSTRING_INDEX(SUBSTRING_INDEX(trimmed_name, ' ', 2), ' ', -1);
            SET last_part = SUBSTRING_INDEX(trimmed_name, ' ', -1);
        WHEN name_parts >= 4 THEN
            -- Four or more parts: first, combine middle parts, last
            SET first_part = SUBSTRING_INDEX(trimmed_name, ' ', 1);
            SET middle_part = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(trimmed_name, ' ', name_parts - 1), ' ', -(name_parts - 2)));
            SET last_part = SUBSTRING_INDEX(trimmed_name, ' ', -1);
        ELSE
            -- Fallback for empty names
            SET first_part = 'Unknown';
            SET middle_part = NULL;
            SET last_part = NULL;
    END CASE;
    
    -- Return the requested part
    CASE part_index
        WHEN 1 THEN RETURN first_part;
        WHEN 2 THEN RETURN middle_part;
        WHEN 3 THEN RETURN last_part;
        ELSE RETURN NULL;
    END CASE;
END//
DELIMITER ;

-- Step 3: Populate new columns with split data
UPDATE students 
SET 
    first_name = split_student_name(name, 1),
    middle_name = split_student_name(name, 2),
    last_name = split_student_name(name, 3)
WHERE name IS NOT NULL;

-- Step 4: Handle any remaining NULL values
UPDATE students 
SET first_name = 'Unknown' 
WHERE first_name IS NULL OR first_name = '';

-- Step 5: Make first_name and last_name NOT NULL (middle_name can remain nullable)
ALTER TABLE students 
MODIFY COLUMN first_name VARCHAR(100) NOT NULL,
MODIFY COLUMN last_name VARCHAR(100) NOT NULL;

-- Step 6: Create indexes for performance
CREATE INDEX idx_students_first_name ON students(first_name);
CREATE INDEX idx_students_last_name ON students(last_name);
CREATE INDEX idx_students_full_name ON students(first_name, last_name);

-- Step 7: Add constraints
ALTER TABLE students 
ADD CONSTRAINT chk_first_name_not_empty CHECK (LENGTH(TRIM(first_name)) > 0),
ADD CONSTRAINT chk_last_name_not_empty CHECK (LENGTH(TRIM(last_name)) > 0);

-- Step 8: Clean up the function (optional - keep for rollback purposes)
-- DROP FUNCTION IF EXISTS split_student_name;

-- Note: Keep the old 'name' column for now to support rollback
-- We'll deprecate it in a future migration after ensuring everything works
-- ALTER TABLE students DROP COLUMN name; -- Don't do this yet!

-- Step 9: Create a computed column view for backward compatibility (optional)
CREATE VIEW student_names_legacy AS 
SELECT 
    student_id,
    CASE 
        WHEN middle_name IS NOT NULL AND middle_name != '' 
        THEN CONCAT(first_name, ' ', middle_name, ' ', last_name)
        ELSE CONCAT(first_name, ' ', last_name)
    END as full_name,
    first_name,
    middle_name,
    last_name
FROM students;