package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.Advertisement;
import com.supermarket.supermarket_ordering_system.repository.AdvertisementRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * AdvertisementController manages promotional banners for the storefront carousel and management portal.
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation, Constructor Injection, Object instantiation.
 * - Procedural Basics: if/else, try/catch exception handling.
 * - Collections: List<Advertisement>, HashMap<String, String>.
 * - File I/O: java.nio.file operations for image storage.
 */
// @RestController: Spring framework component that handles RESTful requests and outputs JSON
@RestController
// @RequestMapping: Base URL mapping for advertisement endpoints
@RequestMapping("/api/advertisements")
// @CrossOrigin: Allows frontend client to access the endpoints
@CrossOrigin("*")
public class AdvertisementController {

    private final AdvertisementRepository adRepo;

    /**
     * Parameterized Constructor for dependency injection.
     */
    public AdvertisementController(AdvertisementRepository adRepo) {
        this.adRepo = adRepo;
    }

    /**
     * [READ OPERATION]
     * GET /api/advertisements
     * Returns all advertisement banners (admin view, newest first).
     */
    @GetMapping
    public List<Advertisement> getAllAds() {
        return adRepo.findAllByOrderByCreatedAtDesc();
    }

    /**
     * [READ OPERATION]
     * GET /api/advertisements/active
     * Returns active advertisement banners ordered by display order (customer carousel).
     */
    @GetMapping("/active")
    public List<Advertisement> getActiveAds() {
        return adRepo.findByIsActiveTrueOrderByDisplayOrderAsc();
    }

    /**
     * [CREATE OPERATION]
     * POST /api/advertisements/upload
     * Handles multipart file upload to save promotional banner images and creates the database record.
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadAd(
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "title", defaultValue = "") String title,
            @RequestParam(value = "linkUrl", defaultValue = "advertisement.html") String linkUrl,
            @RequestParam(value = "displayOrder", defaultValue = "0") int displayOrder) {
        try {
            // Use absolute path for Windows and Tomcat compatibility
            Path uploadDir = Paths.get("uploads/ad-images/").toAbsolutePath();
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            String safeOriginalName = image.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
            String filename = System.currentTimeMillis() + "_" + safeOriginalName;
            Path destination = uploadDir.resolve(filename);
            image.transferTo(destination.toFile());

            // Instantiate and populate entity object
            Advertisement ad = new Advertisement();
            ad.setTitle(title);
            ad.setImageUrl("/ad-images/" + filename);
            ad.setLinkUrl(linkUrl);
            ad.setDisplayOrder(displayOrder);
            ad.setCreatedAt(LocalDateTime.now());

            Advertisement savedAd = adRepo.save(ad);
            return ResponseEntity.ok(savedAd);
        } catch (IOException e) {
            Map<String, String> errorMap = new HashMap<>();
            errorMap.put("error", "Image upload failed: " + e.getMessage());
            return ResponseEntity.status(500).body(errorMap);
        }
    }

    /**
     * [UPDATE OPERATION]
     * PUT /api/advertisements/{id}
     * Updates banner title, link, and display order.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateAd(@PathVariable Long id, @RequestBody Advertisement updated) {
        Optional<Advertisement> opt = adRepo.findById(id);
        if (!opt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Advertisement existing = opt.get();
        existing.setTitle(updated.getTitle());
        existing.setLinkUrl(updated.getLinkUrl());
        existing.setDisplayOrder(updated.getDisplayOrder());
        return ResponseEntity.ok(adRepo.save(existing));
    }

    /**
     * [DELETE OPERATION]
     * DELETE /api/advertisements/{id}
     * Deletes an advertisement banner by its unique ID.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAd(@PathVariable Long id) {
        if (!adRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        adRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * [UPDATE OPERATION]
     * PATCH /api/advertisements/{id}/toggle
     * Toggles the active status of an advertisement banner.
     */
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<?> toggleActive(@PathVariable Long id) {
        Optional<Advertisement> opt = adRepo.findById(id);
        if (!opt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        Advertisement ad = opt.get();
        ad.setActive(!ad.isActive());
        return ResponseEntity.ok(adRepo.save(ad));
    }
}
