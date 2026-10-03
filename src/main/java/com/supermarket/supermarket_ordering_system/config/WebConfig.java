package com.supermarket.supermarket_ordering_system.config;

import java.nio.file.Paths;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WebConfig configures static resource mapping for client image and receipt uploads.
 * Concepts Demonstrated:
 * - Abstraction & Interfaces: WebMvcConfigurer is an interface providing callback methods.
 * - Polymorphism (Method Overriding): @Override provides the specific implementation for addResourceHandlers.
 */
// @Configuration: Spring annotation indicating this class provides framework configuration beans
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Maps public URL paths to local file storage folders so the browser can display uploaded images.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String baseUploadUri = Paths.get("uploads").toAbsolutePath().toUri().toString();
        if (!baseUploadUri.endsWith("/")) {
            baseUploadUri += "/";
        }

        // Product inventory images: /product-images/filename.jpg -> uploads/product-images/
        registry.addResourceHandler("/product-images/**")
                .addResourceLocations(baseUploadUri + "product-images/", "file:uploads/product-images/");

        // Promotional advertisement banner images: /ad-images/filename.png -> uploads/ad-images/
        registry.addResourceHandler("/ad-images/**")
                .addResourceLocations(baseUploadUri + "ad-images/", "file:uploads/ad-images/");

        // Bank transfer receipt uploads: /receipts/** and /uploads/receipts/** -> uploads/receipts/
        registry.addResourceHandler("/receipts/**", "/uploads/receipts/**")
                .addResourceLocations(baseUploadUri + "receipts/", "file:uploads/receipts/");

        // General upload directory fallback: /uploads/** -> uploads/
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(baseUploadUri, "file:uploads/");
    }
}
