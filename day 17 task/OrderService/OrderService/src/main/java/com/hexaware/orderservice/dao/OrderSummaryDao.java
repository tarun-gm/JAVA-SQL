package com.hexaware.orderservice.dao;

import com.hexaware.orderservice.config.ConnectionFactory;
import com.hexaware.orderservice.exception.DataAccessException;
import com.hexaware.orderservice.model.OrderSummary;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Reads the vw_order_summary view and maps each row to an OrderSummary record. */
public class OrderSummaryDao {

    private static final String SQL =
        "SELECT order_id, customer_name, product_name, quantity, total_amount, status, created_at "
      + "FROM vw_order_summary ORDER BY order_id";

    private final ConnectionFactory factory;

    public OrderSummaryDao(ConnectionFactory factory) { this.factory = factory; }

    public List<OrderSummary> findAll() {
        List<OrderSummary> rows = new ArrayList<>();
        try (Connection con = factory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new OrderSummary(
                    rs.getLong("order_id"),
                    rs.getString("customer_name"),
                    rs.getString("product_name"),
                    rs.getInt("quantity"),
                    rs.getBigDecimal("total_amount"),
                    rs.getString("status"),
                    rs.getTimestamp("created_at").toLocalDateTime()));
            }
            return rows;
        } catch (SQLException e) {
            throw new DataAccessException("Could not read vw_order_summary", e);
        }
    }
}
