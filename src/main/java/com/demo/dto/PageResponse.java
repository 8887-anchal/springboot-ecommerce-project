package com.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * FIX: Field was named "page" but OrderService/ProductService pass "pageNumber"
 *      via Page.getNumber(). Renamed to "pageNumber" to match Spring's Page API
 *      and align with the frontend JS which reads data.pageNumber.
 */
@Data
@AllArgsConstructor
public class PageResponse<T> {

    private List<T> content;
    private int     pageNumber;
    private int     pageSize;
    private long    totalElements;
    private int     totalPages;
    private boolean last;
}