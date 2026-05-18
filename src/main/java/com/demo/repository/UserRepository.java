package com.demo.repository;

import com.demo.entity.User;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // ─────────────── Derived Queries ───────────────
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<User> findByActiveTrue();


    // ─────────────── JPQL Queries ───────────────
    @Query("SELECT u FROM User u WHERE u.firstName LIKE %:name% OR u.lastName LIKE %:name%")
    List<User> searchByName(@Param("name") String name);

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    List<User> findByRoleName(@Param("roleName") String roleName);

    @Query("SELECT COUNT(u) FROM User u WHERE u.active = true")
    long countActiveUsers();


    // ─────────────── Projection for Native Query ───────────────
    interface UserOrderCount {
        Long getId();
        String getUsername();
        Long getOrderCount();
    }

    // ─────────────── Native Query (TOP USERS) ───────────────
    @Query(value = """
            SELECT u.id AS id,
                   u.username AS username,
                   COUNT(o.id) AS orderCount
            FROM users u
            LEFT JOIN orders o ON o.user_id = u.id
            GROUP BY u.id, u.username
            ORDER BY orderCount DESC
            """, nativeQuery = true)
    List<UserOrderCount> findTopUsersByOrders(Pageable pageable);


    // ─────────────── EntityGraph ───────────────
    @EntityGraph(attributePaths = {"roles"})
    @Query("SELECT u FROM User u WHERE u.username = :username")
    Optional<User> findByUsernameWithRoles(@Param("username") String username);


    // ─────────────── Update Query ───────────────
    @Modifying
    @Query("UPDATE User u SET u.active = :active WHERE u.id = :id")
    int updateActiveStatus(@Param("id") Long id,
                           @Param("active") boolean active);
}