package com.demo.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Role entity — demonstrates simple @Entity with enum-based name.
 */
@Entity
@Table(name = "roles")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;
}
