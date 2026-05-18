package com.demo.service;

import com.demo.dto.*;
import com.demo.entity.*;
import com.demo.exception.ResourceNotFoundException;
import com.demo.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * FIX: Loop was iterating `for (OrderItem itemReq : req.getItems())` — wrong type.
 *      Must iterate `for (OrderItemRequest itemReq : req.getItems())`.
 *      OrderItemRequest is the DTO; OrderItem is the JPA entity.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository   orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository    userRepository;

    @Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = Exception.class)
    public OrderDTO createOrder(CreateOrderRequest req) {

        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", req.getUserId()));

        Order order = Order.builder()
                .user(user)
                .shippingAddress(req.getShippingAddress())
                .status(Order.Status.PENDING)
                .build();

        // FIX: iterate OrderItemRequest (DTO), not OrderItem (entity)
        for (OrderItemRequest itemReq : req.getItems()) {

            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", itemReq.getProductId()));

            product.reduceStock(itemReq.getQuantity());
            productRepository.save(product);

            OrderItem item = OrderItem.builder()
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .unitPrice(product.getPrice())
                    .build();

            order.addItem(item);
        }

        order.recalculateTotal();
        Order saved = orderRepository.save(order);
        sendOrderConfirmationAsync(saved.getId(), user.getEmail());
        log.info("Order created: id={}, total={}", saved.getId(), saved.getTotalAmount());
        return toDTO(saved);
    }

    public PageResponse<OrderDTO> getOrdersByUser(Long userId, Pageable pageable) {
        Page<OrderDTO> page = orderRepository.findByUserId(userId, pageable).map(this::toDTO);
        return new PageResponse<>(page.getContent(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages(), page.isLast());
    }

    public OrderDTO getById(Long id) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));
        return toDTO(order);
    }

    @Transactional
    public OrderDTO updateStatus(Long id, Order.Status status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));
        order.setStatus(status);
        return toDTO(orderRepository.save(order));
    }

    @Async
    public CompletableFuture<Void> sendOrderConfirmationAsync(Long orderId, String email) {
        log.info("[ASYNC] Sending confirmation email to {} for order #{}", email, orderId);
        return CompletableFuture.completedFuture(null);
    }

    private OrderDTO toDTO(Order order) {
        List<OrderItemDTO> items = order.getItems().stream()
                .map(i -> OrderItemDTO.builder()
                        .id(i.getId())
                        .productId(i.getProduct().getId())
                        .productName(i.getProduct().getName())
                        .quantity(i.getQuantity())
                        .unitPrice(i.getUnitPrice())
                        .lineTotal(i.getLineTotal())
                        .build())
                .collect(Collectors.toList());

        return OrderDTO.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .username(order.getUser().getUsername())
                .status(order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .shippingAddress(order.getShippingAddress())
                .totalItems(items.size())
                .items(items)
                .createdAt(order.getCreatedAt())
                .build();
    }
}