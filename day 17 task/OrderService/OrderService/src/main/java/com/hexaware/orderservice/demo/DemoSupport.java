package com.hexaware.orderservice.demo;

import com.hexaware.orderservice.config.ConnectionFactory;
import java.sql.*;

/** Small helpers used only by the demos (read counters, reset stock). */
final class DemoSupport {
    private DemoSupport() { }

    static void title(String text) {
        System.out.println();
        System.out.println("=".repeat(72));
        System.out.println(text);
        System.out.println("=".repeat(72));
    }

    static int scalar(ConnectionFactory f, String sql, Object... args) {
        try (Connection con = f.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    static int stock(ConnectionFactory f, int productId) {
        return scalar(f, "SELECT stock FROM products WHERE product_id = ?", productId);
    }

    static void setStock(ConnectionFactory f, int productId, int stock) {
        try (Connection con = f.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE products SET stock = ? WHERE product_id = ?")) {
            ps.setInt(1, stock); ps.setInt(2, productId); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
