package com.storefront.search;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;
    private final ProductEmbeddingRepository embeddingRepository;

    public EmbeddingService(EmbeddingModel embeddingModel, ProductEmbeddingRepository embeddingRepository) {
        this.embeddingModel = embeddingModel;
        this.embeddingRepository = embeddingRepository;
    }

    /** Embeds "title + description" and stores it, called whenever a product is created/updated. */
    public void indexProduct(Long productId, String title, String description) {
        String text = title + ". " + (description == null ? "" : description);
        float[] embedding = embeddingModel.embed(text);
        embeddingRepository.upsert(productId, embedding);
    }

    public void removeProduct(Long productId) {
        embeddingRepository.delete(productId);
    }

    public java.util.List<Long> findSimilarProductIds(String query, int limit) {
        float[] queryEmbedding = embeddingModel.embed(query);
        return embeddingRepository.findNearest(queryEmbedding, limit);
    }
}
