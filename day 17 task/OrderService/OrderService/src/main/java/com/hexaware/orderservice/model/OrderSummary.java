package com.hexaware.orderservice.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Row of the vw_order_summary view. */
public record OrderSummary(long orderId, String customerName, String productName,
                           int quantity, BigDecimal totalAmount, String status,
                           LocalDateTime createdAt) { }
