package com.demo.service;

import com.demo.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Scheduled tasks — demonstrates @Scheduled (fixed rate, cron).
 * Runs background jobs without blocking the main thread.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduledTaskService {

    private final OrderRepository   orderRepository;
    private final ProductRepository productRepository;

    /** Runs every 30 seconds — logs business stats */
    @Scheduled(fixedRate = 30_000)
    @Transactional(readOnly = true)
    public void logBusinessStats() {
        BigDecimal revenue   = orderRepository.sumDeliveredOrderRevenue();
        long       products  = productRepository.count();
        log.info("[SCHEDULER] Stats → Revenue: ${}, Products: {}", revenue, products);
    }

    /** Runs daily at midnight — could clean expired sessions, send reports etc. */
    @Scheduled(cron = "0 0 0 * * ?")
    public void dailyMaintenance() {
        log.info("[SCHEDULER] Running daily maintenance...");
        // e.g. archive old orders, send digest emails, etc.
    }

    /** Runs every 5 minutes — checks low-stock products */
    @Scheduled(fixedDelay = 300_000, initialDelay = 10_000)
    @Transactional(readOnly = true)
    public void checkLowStock() {
        var lowStock = productRepository.findByStockQuantityGreaterThan(0)
                .stream().filter(p -> p.getStockQuantity() < 10).toList();
        if (!lowStock.isEmpty()) {
            log.warn("[SCHEDULER] Low stock alert! {} products below 10 units", lowStock.size());
        }
    }
}