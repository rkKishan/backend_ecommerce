package com.storefront.search;

import com.storefront.product.Product;
import com.storefront.product.ProductMapper;
import com.storefront.product.ProductRepository;
import com.storefront.product.dto.ProductResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Semantic search: embeds the free-text query and returns products ordered by
 * cosine distance in pgvector, so intent like "gear for building muscle at home"
 * can match "dumbbells" without a literal keyword match.
 */
@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final EmbeddingService embeddingService;
    private final ProductRepository productRepository;

    public SearchController(EmbeddingService embeddingService, ProductRepository productRepository) {
        this.embeddingService = embeddingService;
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<ProductResponse> search(@RequestParam String q,
                                         @RequestParam(defaultValue = "20") int limit) {
        List<Long> orderedIds = embeddingService.findSimilarProductIds(q, limit);
        if (orderedIds.isEmpty()) {
            return List.of();
        }
        Map<Long, Product> byId = new LinkedHashMap<>();
        productRepository.findAllById(orderedIds).forEach(p -> byId.put(p.getId(), p));
        return orderedIds.stream()
                .map(byId::get)
                .filter(java.util.Objects::nonNull)
                .map(ProductMapper::toResponse)
                .toList();
    }
}
