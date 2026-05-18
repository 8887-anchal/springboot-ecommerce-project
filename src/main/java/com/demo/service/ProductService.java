package com.demo.service;

import com.demo.dto.ProductRequest;
import com.demo.dto.PageResponse;
import com.demo.dto.ProductDTO;
import com.demo.entity.*;
import com.demo.exception.ResourceNotFoundException;
import com.demo.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    // ── GET BY ID ─────────────────────────────────────────────
    @Cacheable(value = "products", key = "#id")
    public ProductDTO getById(Long id) {

        Product p = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product", "id", id));

        return toDTO(p);
    }

    // ── PAGINATION ────────────────────────────────────────────
    @Cacheable(value = "products", key = "'page-' + #pageable.pageNumber + '-' + #pageable.pageSize")
    public PageResponse<ProductDTO> getAll(Pageable pageable) {

        Page<ProductDTO> page = productRepository.findByActiveTrue(pageable)
                .map(this::toDTO);

        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    // ── SEARCH (SPECIFICATION) ────────────────────────────────
    public List<ProductDTO> search(String keyword, Long categoryId,
                                   BigDecimal minPrice, BigDecimal maxPrice) {

        Specification<Product> spec = (root, query, cb) -> cb.conjunction();

        if (keyword != null && !keyword.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("name")),
                            "%" + keyword.toLowerCase() + "%"));
        }

        if (categoryId != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("category").get("id"), categoryId));
        }

        if (minPrice != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("price"), minPrice));
        }

        if (maxPrice != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("price"), maxPrice));
        }

        spec = spec.and((root, query, cb) ->
                cb.isTrue(root.get("active")));

        return productRepository.findAll(spec)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ── BY CATEGORY ───────────────────────────────────────────
    public List<ProductDTO> getByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ── CREATE ────────────────────────────────────────────────
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductDTO create(ProductRequest req, Long creatorUserId) {

        Category category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category", "id", req.getCategoryId()));

        Product product = Product.builder()
                .name(req.getName())
                .description(req.getDescription())
                .price(req.getPrice())
                .stockQuantity(req.getStockQuantity())
                .category(category)
                .createdBy(creatorUserId)
                .active(true)
                .build();

        return toDTO(productRepository.save(product));
    }

    // ── UPDATE ────────────────────────────────────────────────
    @Transactional
    @CachePut(value = "products", key = "#id")
    public ProductDTO update(Long id, ProductRequest req) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product", "id", id));

        Category category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category", "id", req.getCategoryId()));

        product.setName(req.getName());
        product.setDescription(req.getDescription());
        product.setPrice(req.getPrice());
        product.setStockQuantity(req.getStockQuantity());
        product.setCategory(category);

        return toDTO(productRepository.save(product));
    }

    // ── SOFT DELETE ───────────────────────────────────────────
    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public void delete(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product", "id", id));

        product.setActive(false);

        productRepository.save(product);

        log.info("Soft-deleted product id={}", id);
    }

    // ── PROJECTION ────────────────────────────────────────────
    public List<ProductRepository.ProductSummary> getSummaries() {
        return productRepository.findProductSummaries();
    }

    // ── DTO MAPPER ────────────────────────────────────────────
    private ProductDTO toDTO(Product p) {

        return ProductDTO.builder()
                .id(p.getId())
                .name(p.getName())
                .description(p.getDescription())
                .price(p.getPrice())
                .stockQuantity(p.getStockQuantity())
                .active(p.getActive())
                .categoryId(p.getCategory() != null ? p.getCategory().getId() : null)
                .categoryName(p.getCategory() != null ? p.getCategory().getName() : null)
                .createdAt(p.getCreatedAt())
                .build();
    }
}