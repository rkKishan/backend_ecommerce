package com.storefront.product;

import com.storefront.category.Category;
import com.storefront.category.CategoryRepository;
import com.storefront.common.NotFoundException;
import com.storefront.product.dto.ProductRequest;
import com.storefront.product.dto.ProductResponse;
import com.storefront.search.EmbeddingService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final EmbeddingService embeddingService;

    public ProductService(ProductRepository productRepository,
                           CategoryRepository categoryRepository,
                           EmbeddingService embeddingService) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.embeddingService = embeddingService;
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> list(Long categoryId, Pageable pageable) {
        Page<Product> page = categoryId != null
                ? productRepository.findByCategoryId(categoryId, pageable)
                : productRepository.findAll(pageable);
        return page.map(ProductMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return ProductMapper.toResponse(findOrThrow(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        applyRequest(product, request);
        productRepository.save(product);
        embeddingService.indexProduct(product.getId(), product.getTitle(), product.getDescription());
        return ProductMapper.toResponse(product);
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findOrThrow(id);
        applyRequest(product, request);
        productRepository.save(product);
        embeddingService.indexProduct(product.getId(), product.getTitle(), product.getDescription());
        return ProductMapper.toResponse(product);
    }

    @Transactional
    public void delete(Long id) {
        Product product = findOrThrow(id);
        productRepository.delete(product);
        embeddingService.removeProduct(id);
    }

    private void applyRequest(Product product, ProductRequest request) {
        product.setTitle(request.title());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setImageUrl(request.imageUrl());
        product.setStockQuantity(request.stockQuantity());
        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new NotFoundException("Category not found: " + request.categoryId()));
            product.setCategory(category);
        } else {
            product.setCategory(null);
        }
    }

    private Product findOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found: " + id));
    }
}
