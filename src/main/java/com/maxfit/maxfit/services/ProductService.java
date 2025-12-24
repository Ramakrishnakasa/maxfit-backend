package com.maxfit.maxfit.services;

import com.maxfit.maxfit.DTO.ProductRequest;
import com.maxfit.maxfit.DTO.ProductResponse;
import com.maxfit.maxfit.Entity.Category;
import com.maxfit.maxfit.Entity.Product;
import com.maxfit.maxfit.Repository.CategoryRepository;
import com.maxfit.maxfit.Repository.ProductRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository repo;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository repo, CategoryRepository categoryRepository) {
        this.repo = repo;
        this.categoryRepository = categoryRepository;
    }

    // ---------------- LIST PRODUCTS ----------------
    public Page<ProductResponse> list(
            int page,
            int size,
            String q,
            Long categoryId
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Product> result;

        if (categoryId != null) {
            result = repo.findByCategory_Id(categoryId, pageable);
        } else if (q != null && !q.isBlank()) {
            result = repo.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    q, q, pageable
            );
        } else {
            result = repo.findAll(pageable);
        }

        return result.map(this::toResponse);
    }


    // ---------------- GET PRODUCT ----------------
    public Optional<ProductResponse> findById(Long id) {
        return repo.findById(id).map(this::toResponse);
    }

    public List<ProductResponse> getFeaturedProducts() {
        return repo.findByFeaturedTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }


    // ---------------- CREATE PRODUCT ----------------
    @Transactional
    public ProductResponse create(ProductRequest req) {
        Product p = new Product();
        applyFromRequest(p, req);

        // generate slug if missing
        if (!StringUtils.hasText(p.getSlug())) {
            p.setSlug(generateUniqueSlug(req.getName()));
        }

        Product saved = repo.save(p);
        return toResponse(saved);
    }

    // ---------------- UPDATE PRODUCT ----------------
    @Transactional
    public ProductResponse update(Long id, ProductRequest req) {
        Product p = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        applyFromRequest(p, req);

        // ensure slug remains unique if name changed
        if (!StringUtils.hasText(p.getSlug())) {
            p.setSlug(generateUniqueSlug(req.getName()));
        }

        Product saved = repo.save(p);
        return toResponse(saved);
    }

    // ---------------- DELETE PRODUCT ----------------
    @Transactional
    public void delete(Long id) {
        repo.deleteById(id);
    }

    // ---------------- TOGGLE FEATURED ----------------
    @Transactional
    public ProductResponse toggleFeatured(Long id) {
        Product product = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        product.setFeatured(!product.getFeatured());
        Product saved = repo.save(product);

        return toResponse(saved);
    }

    // ---------------- APPLY REQUEST TO ENTITY ----------------
    private void applyFromRequest(Product p, ProductRequest req) {
        p.setName(req.getName());
        p.setDescription(req.getDescription());
        p.setPrice(req.getPrice());
        p.setStock(req.getStock() == null ? 0 : req.getStock());
        p.setFeatured(req.getFeatured() == null ? false : req.getFeatured());
        p.setImageUrl(req.getImageUrl());

        // ✅ CATEGORY HANDLING (IMPORTANT PART)
        if (req.getCategoryId() != null) {
            Category category = categoryRepository.findById(req.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found"));
            p.setCategory(category);
        }
    }

    // ---------------- ENTITY → RESPONSE DTO ----------------
    private ProductResponse toResponse(Product p) {
        ProductResponse r = new ProductResponse();
        if (p.getCategory() != null) {
            r.setCategory(p.getCategory().getName());
        }

        r.setId(p.getId());
        r.setName(p.getName());
        r.setSlug(p.getSlug());
        r.setDescription(p.getDescription());
        r.setPrice(p.getPrice());
        r.setStock(p.getStock());
        r.setFeatured(p.getFeatured());
        r.setImageUrl(p.getImageUrl());

        // (we will expose category later, not now)
        return r;
    }

    // ---------------- SLUG HELPERS ----------------
    private String generateUniqueSlug(String name) {
        String base = slugify(name);
        String slug = base;
        int i = 1;

        while (repo.existsBySlug(slug)) {
            slug = base + "-" + i++;
        }

        return slug;
    }

    private String slugify(String input) {
        if (input == null) return null;
        return input.trim()
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }
}
