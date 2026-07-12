-- Product embeddings switched from OpenAI text-embedding-3-small (1536 dims)
-- to a local sentence-transformers/all-MiniLM-L6-v2 model (384 dims), since
-- Claude has no embeddings endpoint. Existing vectors are incompatible with
-- the new model and must be regenerated (re-save each product once deployed).
DROP INDEX IF EXISTS idx_product_embeddings_hnsw;

TRUNCATE TABLE product_embeddings;

ALTER TABLE product_embeddings
    ALTER COLUMN embedding TYPE vector(384);

CREATE INDEX idx_product_embeddings_hnsw ON product_embeddings
    USING hnsw (embedding vector_cosine_ops);
