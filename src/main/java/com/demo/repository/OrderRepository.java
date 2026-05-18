package com.demo.repository;

import com.demo.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * FIX: findByIdWithItems() now returns Optional<Order> (not bare Order).
 *      OrderService calls .orElseThrow() on it — this avoids NullPointerException
 *      when the order does not exist.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findByUserId(Long userId, Pageable pageable);

    List<Order> findByStatus(Order.Status status);

    // FIX: return Optional so callers can orElseThrow()
    @Query("SELECT o FROM Order o JOIN FETCH o.items i JOIN FETCH i.product WHERE o.id = :id")
    Optional<Order> findByIdWithItems(@Param("id") Long id);

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = 'DELIVERED'")
    BigDecimal sumDeliveredOrderRevenue();

    @Query(value = """
        SELECT o.status, COUNT(o.id) as count, SUM(o.total_amount) as total
        FROM orders o GROUP BY o.status
        """, nativeQuery = true)
    List<Object[]> getOrderStatsByStatus();
}