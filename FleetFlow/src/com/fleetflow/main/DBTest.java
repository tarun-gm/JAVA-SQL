
package com.fleetflow.main;

import com.fleetflow.util.DBConnection;
import java.sql.Connection;

public class DBTest {
    public static void main(String[] args) {
        try {
            Connection con = DBConnection.getConnection();

            if (con != null && !con.isClosed()) {
                System.out.println("================================");
                System.out.println("FLEETFLOW DATABASE CONNECTION");
                System.out.println("MySQL Connected Successfully!");
                System.out.println("Database: " + con.getCatalog());
                System.out.println("================================");
            }

            DBConnection.closeConnection();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
