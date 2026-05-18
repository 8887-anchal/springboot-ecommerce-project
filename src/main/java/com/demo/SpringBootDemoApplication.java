package com.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * ╔══════════════════════════════════════════════════════════╗
 * ║         SPRING BOOT COMPREHENSIVE DEMO APP               ║
 * ║                                                          ║
 * ║  Concepts covered:                                       ║
 * ║  ✅ Spring Boot Auto-configuration                       ║
 * ║  ✅ Spring Data JPA (ORM, Relationships, JPQL, Native)   ║
 * ║  ✅ Spring Security + JWT                                ║
 * ║  ✅ REST API (CRUD, Pagination, Filtering)               ║
 * ║  ✅ Bean Validation (JSR-380)                            ║
 * ║  ✅ AOP (Logging, Performance, Transaction advice)       ║
 * ║  ✅ Caching (@Cacheable, @CacheEvict)                    ║
 * ║  ✅ Exception Handling (@ControllerAdvice)               ║
 * ║  ✅ DTO Pattern + MapStruct                              ║
 * ║  ✅ JPA Auditing (createdAt, updatedAt)                  ║
 * ║  ✅ Custom Queries (JPQL + Native SQL)                   ║
 * ║  ✅ Transactions (@Transactional)                        ║
 * ║  ✅ Scheduling (@Scheduled)                              ║
 * ║  ✅ Async (@Async)                                       ║
 * ║  ✅ Actuator (Health, Metrics)                           ║
 * ║  ✅ OpenAPI / Swagger UI                                 ║
 * ╚══════════════════════════════════════════════════════════╝
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableCaching
@EnableAsync
@EnableScheduling
public class SpringBootDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringBootDemoApplication.class, args);
    }
}
