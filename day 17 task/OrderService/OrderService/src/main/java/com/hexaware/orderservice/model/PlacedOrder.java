package com.hexaware.orderservice.model;

import java.math.BigDecimal;

/** OUT parameters returned by sp_place_order. */
public record PlacedOrder(long orderId, BigDecimal total) { }
