package com.demo.controller;

import com.demo.dto.ProductRequest;
import com.demo.repository.ProductRepository.ProductSummary;
import com.demo.dto.ProductDTO;
import com.demo.dto.PageResponse;
import com.demo.dto.ApiResponse;
import com.demo.service.ProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product management APIs")
public class ProductController {

    private final ProductService productService;

    // ───────────────────────── GET ALL ─────────────────────────
    @GetMapping
    public ResponseEntity<PageResponse<ProductDTO>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(productService.getAll(pageable));
    }

    // ───────────────────────── SEARCH ─────────────────────────
    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {

        return ResponseEntity.ok(
                productService.search(keyword, categoryId, minPrice, maxPrice)
        );
    }

    // ───────────────────────── GET BY ID ─────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getById(id));
    }

    // ───────────────────────── BY CATEGORY ─────────────────────────
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductDTO>> getByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(productService.getByCategory(categoryId));
    }

    // ───────────────────────── SUMMARIES (FIXED) ─────────────────────────
    @GetMapping("/summaries")
    public ResponseEntity<List<ProductSummary>> getSummaries() {
        return ResponseEntity.ok(productService.getSummaries());
    
    }

    // ───────────────────────── CREATE ─────────────────────────
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ProductDTO> create(
            @Valid @RequestBody ProductRequest req,
            @AuthenticationPrincipal UserDetails currentUser) {

        Long userId = extractUserId(currentUser);

        ProductDTO created = productService.create(req, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ───────────────────────── UPDATE ─────────────────────────
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ProductDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest req) {

        return ResponseEntity.ok(productService.update(id, req));
    }

    // ───────────────────────── DELETE ─────────────────────────
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {

        productService.delete(id);

        return ResponseEntity.ok(
                ApiResponse.ok("Product deactivated", null)
        );
    }

    // ───────────────────────── USER ID EXTRACTION ─────────────────────────
    private Long extractUserId(UserDetails user) {

        // TODO: Replace with JWT parsing or DB lookup
        // Example:
        // return jwtService.extractUserId(user);

        return 1L;
    }
}