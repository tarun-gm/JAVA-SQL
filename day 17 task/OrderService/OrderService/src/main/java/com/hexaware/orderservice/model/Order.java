package com.hexaware.orderservice.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Row of the orders table. orderId is 0 for a not-yet-saved order. */
public record Order(long orderId, String customerName, int productId, int quantity,
                    BigDecimal totalAmount, String status, LocalDateTime createdAt) {

    public static Order newOrder(String customer, int productId, int qty, BigDecimal total) {
        return new Order(0, customer, productId, qty, total, "PENDING", null);
    }
}
