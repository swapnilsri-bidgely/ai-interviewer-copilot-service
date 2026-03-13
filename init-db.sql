-- Enable pgvector extension (requires pgvector/pgvector Docker image)
CREATE EXTENSION IF NOT EXISTS vector;

-- The JPA entities auto-create tables via ddl-auto=update,
-- but if you want native vector columns, use this migration:
--
-- ALTER TABLE jobs ADD COLUMN IF NOT EXISTS description_vector vector(1536);
-- ALTER TABLE candidates ADD COLUMN IF NOT EXISTS resume_vector vector(1536);
-- CREATE INDEX IF NOT EXISTS idx_jobs_vector ON jobs USING ivfflat (description_vector vector_cosine_ops);
-- CREATE INDEX IF NOT EXISTS idx_candidates_vector ON candidates USING ivfflat (resume_vector vector_cosine_ops);
