package com.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {

    private Long id;

    private Long userId;
    private String username;

    private List<OrderItemDTO> items;

    private Integer totalItems;

    private BigDecimal totalAmount;

    private String status;   // ✅ FIX: STRING (NOT ENUM)

    private String shippingAddress;

    private LocalDateTime createdAt;
}