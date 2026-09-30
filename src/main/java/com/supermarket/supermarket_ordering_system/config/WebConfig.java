package com.supermarket.supermarket_ordering_system.config;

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
        // Product inventory images: /product-images/filename.jpg -> uploads/product-images/
        registry.addResourceHandler("/product-images/**")
                .addResourceLocations("file:uploads/product-images/");

        // Promotional advertisement banner images: /ad-images/filename.png -> uploads/ad-images/
        registry.addResourceHandler("/ad-images/**")
                .addResourceLocations("file:uploads/ad-images/");

        // Bank transfer receipt uploads: /receipts/filename.png -> uploads/receipts/
        registry.addResourceHandler("/receipts/**")
                .addResourceLocations("file:uploads/receipts/");
    }
}
