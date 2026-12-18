package com.hexaware.orderservice.dao;

import com.hexaware.orderservice.config.ConnectionFactory;
import com.hexaware.orderservice.exception.DataAccessException;
import com.hexaware.orderservice.model.Order;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * CRUD on the orders table. Every statement is a PreparedStatement and every
 * Connection / PreparedStatement / ResultSet is closed by try-with-resources.
 */
public class OrderDaoImpl implements OrderDao {

    private static final String INSERT =
        "INSERT INTO orders (customer_name, product_id, quantity, total_amount, status) VALUES (?,?,?,?,?)";
    private static final String SELECT_BY_ID =
        "SELECT order_id, customer_name, product_id, quantity, total_amount, status, created_at "
      + "FROM orders WHERE order_id = ?";
    private static final String SELECT_ALL =
        "SELECT order_id, customer_name, product_id, quantity, total_amount, status, created_at "
      + "FROM orders ORDER BY order_id";
    private static final String UPDATE_STATUS = "UPDATE orders SET status = ? WHERE order_id = ?";
    private static final String DELETE = "DELETE FROM orders WHERE order_id = ?";

    private final ConnectionFactory factory;

    public OrderDaoImpl(ConnectionFactory factory) { this.factory = factory; }

    @Override
    public long create(Order o) {
        try (Connection con = factory.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.customerName());
            ps.setInt(2, o.productId());
            ps.setInt(3, o.quantity());
            ps.setBigDecimal(4, o.totalAmount());
            ps.setString(5, o.status());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                throw new DataAccessException("Insert succeeded but no key returned", null);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not create order", e);
        }
    }

    @Override
    public Optional<Order> findById(long orderId) {
        try (Connection con = factory.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read order " + orderId, e);
        }
    }

    @Override
    public boolean updateStatus(long orderId, String newStatus) {
        try (Connection con = factory.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_STATUS)) {
            ps.setString(1, newStatus);
            ps.setLong(2, orderId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Could not update order " + orderId, e);
        }
    }

    @Override
    public boolean delete(long orderId) {
        try (Connection con = factory.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {
            ps.setLong(1, orderId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete order " + orderId, e);
        }
    }

    @Override
    public List<Order> list() {
        List<Order> result = new ArrayList<>();
        try (Connection con = factory.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(map(rs));
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Could not list orders", e);
        }
    }

    private static Order map(ResultSet rs) throws SQLException {
        return new Order(
            rs.getLong("order_id"),
            rs.getString("customer_name"),
            rs.getInt("product_id"),
            rs.getInt("quantity"),
            rs.getBigDecimal("total_amount"),
            rs.getString("status"),
            rs.getTimestamp("created_at").toLocalDateTime());
    }
}
