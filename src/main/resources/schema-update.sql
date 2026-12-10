-- =========================================================================
-- DATABASE MIGRATION SCRIPT: QUESTION PROVENANCE & DIFFICULTY NORMALIZATION
-- Project: Placement DSA Daily Problem with Guidance Hint
-- Platform: MySQL 8.0+ / MariaDB / Compatible RDBMS
-- =========================================================================

-- Step 1: Ensure Difficulty column is normalized to VARCHAR(20)
ALTER TABLE daily_problems MODIFY COLUMN difficulty VARCHAR(20) NOT NULL DEFAULT 'Medium';

-- Step 2: Add provenance and verification columns if they do not exist
ALTER TABLE daily_problems
    ADD COLUMN IF NOT EXISTS source_type VARCHAR(50) DEFAULT 'COMMUNITY_REPORTED',
    ADD COLUMN IF NOT EXISTS source_name VARCHAR(255) DEFAULT 'Community Reported Interview Experiences / Public Domain DSA Patterns',
    ADD COLUMN IF NOT EXISTS source_url VARCHAR(512) NULL,
    ADD COLUMN IF NOT EXISTS company_name VARCHAR(255) NULL,
    ADD COLUMN IF NOT EXISTS role_name VARCHAR(255) DEFAULT 'Software Development Engineer (SDE-1 / SDE-2)',
    ADD COLUMN IF NOT EXISTS reported_year INT NULL,
    ADD COLUMN IF NOT EXISTS verification_status VARCHAR(100) DEFAULT 'COMMUNITY_REPORTED_PATTERN';

-- Step 3: Normalize any existing inconsistent difficulty casing
UPDATE daily_problems SET difficulty = 'Easy' WHERE UPPER(difficulty) IN ('EASY', 'BEGINNER', 'E');
UPDATE daily_problems SET difficulty = 'Medium' WHERE UPPER(difficulty) IN ('MEDIUM', 'INTERMEDIATE', 'MED', 'M');
UPDATE daily_problems SET difficulty = 'Hard' WHERE UPPER(difficulty) IN ('HARD', 'ADVANCED', 'H');

-- Step 4: Populate provenance default values for legacy question records
UPDATE daily_problems
SET source_type = 'COMMUNITY_REPORTED',
    source_name = 'Community Reported Interview Experiences / Public Domain DSA Patterns',
    role_name = 'Software Development Engineer (SDE-1 / SDE-2)',
    verification_status = 'COMMUNITY_REPORTED_PATTERN'
WHERE source_name IS NULL;

-- Step 5: Add index on difficulty and topic for fast filtering
CREATE INDEX IF NOT EXISTS idx_problems_difficulty ON daily_problems(difficulty);
CREATE INDEX IF NOT EXISTS idx_problems_topic ON daily_problems(topic);
CREATE INDEX IF NOT EXISTS idx_problems_source_type ON daily_problems(source_type);

-- Step 6: Aptitude Questions Difficulty Normalization
ALTER TABLE aptitude_questions MODIFY COLUMN difficulty VARCHAR(20) NOT NULL DEFAULT 'Medium';
UPDATE aptitude_questions SET difficulty = 'Easy' WHERE UPPER(difficulty) IN ('EASY', 'BEGINNER');
UPDATE aptitude_questions SET difficulty = 'Medium' WHERE UPPER(difficulty) IN ('MEDIUM', 'INTERMEDIATE');
UPDATE aptitude_questions SET difficulty = 'Hard' WHERE UPPER(difficulty) IN ('HARD', 'ADVANCED');
CREATE INDEX IF NOT EXISTS idx_aptitude_category_difficulty ON aptitude_questions(category, difficulty);
