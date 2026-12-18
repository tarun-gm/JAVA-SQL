package com.hexaware.orderservice.service;

import com.hexaware.orderservice.config.ConnectionFactory;
import com.hexaware.orderservice.exception.DataAccessException;
import com.hexaware.orderservice.exception.InsufficientStockException;
import com.hexaware.orderservice.exception.ProductNotFoundException;
import com.hexaware.orderservice.model.PlacedOrder;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

/**
 * Places an order through sp_place_order using CallableStatement.
 *   IN : customer, productId, quantity
 *   OUT: orderId, total
 * The transaction is controlled here: autoCommit(false), commit on success,
 * rollback if the procedure signals an error.
 * Each call opens its OWN connection -> safe to call from many threads.
 */
public class OrderPlacementService {

    private static final String CALL = "{call sp_place_order(?, ?, ?, ?, ?)}";

    private final ConnectionFactory factory;

    public OrderPlacementService(ConnectionFactory factory) { this.factory = factory; }

    public PlacedOrder placeOrder(String customer, int productId, int quantity) {
        try (Connection con = factory.getConnection()) {
            con.setAutoCommit(false);
            try (CallableStatement cs = con.prepareCall(CALL)) {
                cs.setString(1, customer);
                cs.setInt(2, productId);
                cs.setInt(3, quantity);
                cs.registerOutParameter(4, Types.BIGINT);
                cs.registerOutParameter(5, Types.DECIMAL);
                cs.execute();

                long orderId = cs.getLong(4);
                BigDecimal total = cs.getBigDecimal(5);
                con.commit();
                return new PlacedOrder(orderId, total);
            } catch (SQLException e) {
                rollbackQuietly(con);
                throw translate(e);
            }
        } catch (SQLException e) {                 // from close()/setAutoCommit
            throw new DataAccessException("Order placement failed (SQLState=" + e.getSQLState() + ")", e);
        }
    }

    private static void rollbackQuietly(Connection con) {
        try { con.rollback(); } catch (SQLException ignored) { }
    }

    private static RuntimeException translate(SQLException e) {
        return switch (String.valueOf(e.getSQLState())) {
            case "45000" -> new InsufficientStockException("Insufficient stock - order rolled back", e);
            case "45001" -> new ProductNotFoundException("Product not found - order rolled back", e);
            default      -> new DataAccessException("Order placement failed (SQLState=" + e.getSQLState() + ")", e);
        };
    }
}
