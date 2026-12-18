package com.hexaware.orderservice.dao;

import com.hexaware.orderservice.model.Order;
import java.util.List;
import java.util.Optional;

public interface OrderDao {
    long create(Order order);                       // returns generated id
    Optional<Order> findById(long orderId);
    boolean updateStatus(long orderId, String newStatus);
    boolean delete(long orderId);
    List<Order> list();
}
