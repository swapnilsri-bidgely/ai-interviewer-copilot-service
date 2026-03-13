-- MySQL initialization script
-- JPA auto-creates tables via ddl-auto=update, but this ensures
-- the database exists with correct charset and any custom indexes.

CREATE DATABASE IF NOT EXISTS resume_matcher
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE resume_matcher;

-- Grant privileges to app user (if using MYSQL_USER in docker-compose)
-- GRANT ALL PRIVILEGES ON resume_matcher.* TO 'appuser'@'%';
-- FLUSH PRIVILEGES;

-- Optional: create full-text indexes for text search (alternative to vector search)
-- These are created after Hibernate generates tables on first startup.
-- Run manually after first boot:
--
-- ALTER TABLE jobs ADD FULLTEXT INDEX idx_jobs_description (description);
-- ALTER TABLE candidates ADD FULLTEXT INDEX idx_candidates_resume (resume_text);
