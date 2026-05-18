package com.demo.controller;

import com.demo.repository.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.PageRequest;

import java.util.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin-only dashboard endpoints")
public class AdminController {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {

        Map<String, Object> stats = new LinkedHashMap<>();

        stats.put("totalUsers", userRepository.count());
        stats.put("activeUsers", userRepository.countActiveUsers());
        stats.put("totalProducts", productRepository.count());
        stats.put("totalOrders", orderRepository.count());
        stats.put("totalRevenue", orderRepository.sumDeliveredOrderRevenue());

        // ─────────────── Order status stats ───────────────
        List<Object[]> orderStats = orderRepository.getOrderStatsByStatus();
        List<Map<String, Object>> statusBreakdown = new ArrayList<>();

        for (Object[] row : orderStats) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("status", row[0]);
            entry.put("count", row[1]);
            entry.put("total", row[2]);
            statusBreakdown.add(entry);
        }

        stats.put("ordersByStatus", statusBreakdown);


        // ─────────────── TOP USERS FIXED ───────────────
        List<UserRepository.UserOrderCount> topUsers =
                userRepository.findTopUsersByOrders(PageRequest.of(0, 5));
        stats.put("topUsersByOrders", topUsers.stream().map(u -> Map.of(
                "id", u.getId(),
                "username", u.getUsername(),
                "orderCount", u.getOrderCount()
        )).toList());

        return ResponseEntity.ok(stats);
    }


    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(
                userRepository.findAll().stream().map(u -> Map.of(
                        "id", u.getId(),
                        "username", u.getUsername(),
                        "email", u.getEmail(),
                        "active", u.getActive(),
                        "roles", u.getRoles().stream().map(r -> r.getName()).toList()
                )).toList()
        );
    }
}