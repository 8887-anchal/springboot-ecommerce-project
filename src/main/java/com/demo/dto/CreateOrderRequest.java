package com.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * FIX: getItems() was returning OrderItem[] (the JPA entity) instead of
 *      List<OrderItemRequest> (the DTO). This caused a type mismatch in
 *      OrderService.createOrder() and broke deserialization from JSON.
 */
@Data
public class CreateOrderRequest {

    @NotNull
    private Long userId;

    @NotBlank
    private String shippingAddress;

    @NotNull
    @Size(min = 1)
    private List<OrderItemRequest> items;
}