package com.maxfit.maxfit.Repository;

import com.maxfit.maxfit.Entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Custom query method to get only featured products (featured = true).
     * Example: SELECT * FROM products WHERE featured = true LIMIT ... OFFSET ...
     */
    Page<Product> findByFeaturedTrue(Pageable pageable);

    /**
     * Custom query method for searching by name (case-insensitive).
     * Example: SELECT * FROM products WHERE LOWER(name) LIKE %whey% LIMIT ... OFFSET ...
     */
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Page<Product> findByCategory_Id(Long categoryId, Pageable pageable);
    Page<Product> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String q, String q1, Pageable pageable);
    List<Product> findByFeaturedTrue();

    boolean existsBySlug(String slug);
}
