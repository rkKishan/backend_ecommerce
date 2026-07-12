package com.storefront.review;

import java.util.List;

/** Structured shape the LLM is asked to fill in for {@link ReviewSummaryService}. */
record ReviewHighlights(List<String> highlights) {
}
