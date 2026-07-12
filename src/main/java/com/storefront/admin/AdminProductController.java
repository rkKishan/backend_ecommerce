package com.storefront.admin;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Suggestion-only endpoint: the admin UI calls this to pre-fill the "new product"
 * form, then submits the (possibly edited) result to POST /api/products as usual.
 */
@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    private final AdminTaggingService adminTaggingService;

    public AdminProductController(AdminTaggingService adminTaggingService) {
        this.adminTaggingService = adminTaggingService;
    }

    @PostMapping("/auto-tag")
    public AutoTagResponse autoTag(@Valid @RequestBody AutoTagRequest request) {
        return adminTaggingService.suggest(request);
    }
}
