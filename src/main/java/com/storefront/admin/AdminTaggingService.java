package com.storefront.admin;

import com.storefront.category.Category;
import com.storefront.category.CategoryRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.model.Media;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.core.io.UrlResource;

import java.net.URI;
import java.net.MalformedURLException;
import java.util.List;

/**
 * Turns a staff-supplied image + rough description into an SEO-ready title,
 * full description, and a best-fit existing category — the admin still reviews
 * the suggestion before it's saved as a real product via ProductController.
 */
@Service
public class AdminTaggingService {

    private final ChatClient chatClient;
    private final CategoryRepository categoryRepository;

    public AdminTaggingService(ChatClient chatClient, CategoryRepository categoryRepository) {
        this.chatClient = chatClient;
        this.categoryRepository = categoryRepository;
    }

    public AutoTagResponse suggest(AutoTagRequest request) {
        List<Category> categories = categoryRepository.findAll();
        String categoryNames = categories.stream().map(Category::getName).reduce("", (a, b) -> a + b + ", ");

        String instructions = """
                You are an e-commerce catalog assistant. Given a product photo (if provided)
                and a short staff description, produce:
                - an SEO-optimized product title (under 70 characters)
                - a detailed, sales-ready product description (2-4 sentences)
                - the single best-fit category, chosen EXACTLY from this list: %s

                Staff description: %s
                """.formatted(categoryNames, request.basicDescription());

        UserMessage message = new UserMessage(instructions);
        if (request.imageUrl() != null && !request.imageUrl().isBlank()) {
            try {
                message = new UserMessage(instructions,
                        new Media(MimeTypeUtils.IMAGE_JPEG,
                                new UrlResource(URI.create(request.imageUrl()))));
            }
            catch (MalformedURLException ex) {
                // If the image URL is invalid, continue without media.
            }
        }

        ProductTagSuggestion suggestion = chatClient.prompt()
                .messages(message)
                .call()
                .entity(ProductTagSuggestion.class);

        Long categoryId = categories.stream()
                .filter(c -> c.getName().equalsIgnoreCase(suggestion.categoryName()))
                .map(Category::getId)
                .findFirst()
                .orElse(null);

        return new AutoTagResponse(suggestion.seoTitle(), suggestion.description(),
                suggestion.categoryName(), categoryId);
    }
}
