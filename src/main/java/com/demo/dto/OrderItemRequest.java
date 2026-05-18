package com.demo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * FIX: Added proper validation annotations (@NotNull, @Min).
 */
@Data
public class OrderItemRequest {

    @NotNull
    @Min(1)
    private Long productId;

    @NotNull
    @Min(1)
    private Integer quantity;
}