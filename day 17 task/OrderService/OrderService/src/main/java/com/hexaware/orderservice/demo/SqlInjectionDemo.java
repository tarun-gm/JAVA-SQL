package com.hexaware.orderservice.demo;

import com.hexaware.orderservice.config.ConnectionFactory;
import java.sql.*;

/** Task 3 - SQL injection with Statement (concatenation) vs PreparedStatement. */
public class SqlInjectionDemo {

    public static void run(ConnectionFactory f) {
        DemoSupport.title("TASK 3 - SQL injection: Statement vs PreparedStatement");
        String attack = "nobody' OR '1'='1";
        String legit  = "alice";

        System.out.println("-- VULNERABLE: Statement built by string concatenation");
        System.out.println("   legit input  : " + legit);
        System.out.println("   rows returned: " + unsafe(f, legit, false));
        System.out.println("   attack input : " + attack);
        System.out.println("   rows returned: " + unsafe(f, attack, true) + "   <-- ALL customers leaked!");

        System.out.println();
        System.out.println("-- SAFE: PreparedStatement with ? placeholder");
        System.out.println("   attack input : " + attack);
        System.out.println("   rows returned: " + safe(f, attack) + "   <-- treated as a plain name, no match");
        System.out.println("   legit input  : " + legit);
        System.out.println("   rows returned: " + safe(f, legit));
    }

    /** DO NOT WRITE CODE LIKE THIS - kept here only to demonstrate the flaw. */
    private static int unsafe(ConnectionFactory f, String customer, boolean showSql) {
        String sql = "SELECT order_id, customer_name FROM orders WHERE customer_name = '" + customer + "'";
        if (showSql) System.out.println("   executed SQL : " + sql);
        int count = 0;
        try (Connection con = f.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) count++;
        } catch (SQLException e) { throw new RuntimeException(e); }
        return count;
    }

    private static int safe(ConnectionFactory f, String customer) {
        String sql = "SELECT order_id, customer_name FROM orders WHERE customer_name = ?";
        int count = 0;
        try (Connection con = f.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, customer);                    // value is sent as DATA, never parsed as SQL
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) count++; }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return count;
    }
}
