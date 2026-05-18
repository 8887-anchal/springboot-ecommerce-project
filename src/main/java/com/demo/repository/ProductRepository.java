package com.demo.repository;

import com.demo.entity.Product;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository
        extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    // ───────────────────────── PAGINATION ─────────────────────────
    Page<Product> findByActiveTrue(Pageable pageable);

    // ───────────────────────── DERIVED QUERIES ─────────────────────────
    List<Product> findByCategoryId(Long categoryId);

    List<Product> findByPriceBetween(BigDecimal min, BigDecimal max);

    List<Product> findByNameContainingIgnoreCase(String keyword);

    List<Product> findByStockQuantityGreaterThan(int minStock);

    // ───────────────────────── FETCH CATEGORY (AVOID N+1) ─────────────────────────
    @Query("SELECT DISTINCT p FROM Product p JOIN FETCH p.category WHERE p.active = true")
    List<Product> findAllActiveWithCategory();

    // ───────────────────────── AGGREGATES ─────────────────────────
    @Query("SELECT AVG(p.price) FROM Product p WHERE p.category.id = :categoryId")
    BigDecimal findAvgPriceByCategoryId(@Param("categoryId") Long categoryId);

    @Query("SELECT MAX(p.price) FROM Product p WHERE p.active = true")
    BigDecimal findMaxPrice();

    // ───────────────────────── PROJECTION ─────────────────────────
    @Query("""
        SELECT p.id AS id,
               p.name AS name,
               p.price AS price
        FROM Product p
        WHERE p.active = true
    """)
    List<ProductSummary> findProductSummaries();

    // ───────────────────────── NATIVE QUERY ─────────────────────────
    @Query(value = """
            SELECT p.* 
            FROM products p
            INNER JOIN categories c ON p.category_id = c.id
            WHERE c.name = :categoryName
              AND p.active = true
            ORDER BY p.price ASC
            """, nativeQuery = true)
    List<Product> findByCategoryNameNative(@Param("categoryName") String categoryName);

    // ───────────────────────── PROJECTION INTERFACE ─────────────────────────
    interface ProductSummary {
        Long getId();
        String getName();
        BigDecimal getPrice();
    }
}