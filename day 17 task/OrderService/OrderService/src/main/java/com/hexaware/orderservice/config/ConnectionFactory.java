package com.hexaware.orderservice.config;

import com.hexaware.orderservice.exception.DataAccessException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Hands out a NEW connection on every call. A JDBC Connection is not safe to
 * share between threads, so every task / DAO call asks the factory for its own.
 * (In production this class would be replaced by a pooled DataSource.)
 */
public class ConnectionFactory {

    private final DbConfig config;

    public ConnectionFactory(DbConfig config) { this.config = config; }

    public Connection getConnection() {
        try {
            return DriverManager.getConnection(config.url(), config.user(), config.password());
        } catch (SQLException e) {
            // Message intentionally omits URL/credentials.
            throw new DataAccessException("Unable to open database connection (SQLState="
                    + e.getSQLState() + ")", e);
        }
    }
}
