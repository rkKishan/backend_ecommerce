package com.storefront.search;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Raw JDBC access for the product_embeddings table. Plain Spring Data JPA has no
 * first-class mapping for the pgvector `vector` column type, so similarity search
 * and upserts go through JdbcTemplate with the pgvector text literal format
 * ("[0.1,0.2,...]") instead.
 */
@Repository
public class ProductEmbeddingRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProductEmbeddingRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void upsert(Long productId, float[] embedding) {
        String literal = toVectorLiteral(embedding);
        jdbcTemplate.update("""
                INSERT INTO product_embeddings (product_id, embedding, updated_at)
                VALUES (?, ?::vector, now())
                ON CONFLICT (product_id)
                DO UPDATE SET embedding = EXCLUDED.embedding, updated_at = now()
                """, productId, literal);
    }

    public List<Long> findNearest(float[] queryEmbedding, int limit) {
        String literal = toVectorLiteral(queryEmbedding);
        return jdbcTemplate.query("""
                SELECT product_id
                FROM product_embeddings
                ORDER BY embedding <=> ?::vector
                LIMIT ?
                """, (rs, rowNum) -> rs.getLong("product_id"), literal, limit);
    }

    public void delete(Long productId) {
        jdbcTemplate.update("DELETE FROM product_embeddings WHERE product_id = ?", productId);
    }

    private String toVectorLiteral(float[] embedding) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(embedding[i]);
        }
        return sb.append(']').toString();
    }
}
