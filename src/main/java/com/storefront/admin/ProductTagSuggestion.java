package com.storefront.admin;

/** Structured shape the LLM fills in for {@link AdminTaggingService}. */
record ProductTagSuggestion(String seoTitle, String description, String categoryName) {
}
