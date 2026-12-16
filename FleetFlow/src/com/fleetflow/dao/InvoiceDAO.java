
package com.fleetflow.dao;

import com.fleetflow.util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {

    public boolean addInvoice(int rentalID, double totalAmount,
                              double lateFee, LocalDate issuedDate) {

        String sql = "INSERT INTO Invoice (RentalID, TotalAmount, LateFee, IssuedDate) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, rentalID);
            ps.setDouble(2, totalAmount);
            ps.setDouble(3, lateFee);
            ps.setDate(4, Date.valueOf(issuedDate));

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String> getAllInvoices() {

        List<String> invoices = new ArrayList<>();
        String sql = "SELECT * FROM Invoice";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                invoices.add(
                    "InvoiceID=" + rs.getInt("InvoiceID")
                    + ", RentalID=" + rs.getInt("RentalID")
                    + ", TotalAmount=" + rs.getBigDecimal("TotalAmount")
                    + ", LateFee=" + rs.getBigDecimal("LateFee")
                    + ", IssuedDate=" + rs.getDate("IssuedDate")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return invoices;
    }

    public String getInvoiceById(int invoiceID) {

        String sql = "SELECT * FROM Invoice WHERE InvoiceID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, invoiceID);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return "InvoiceID=" + rs.getInt("InvoiceID")
                            + ", RentalID=" + rs.getInt("RentalID")
                            + ", TotalAmount=" + rs.getBigDecimal("TotalAmount")
                            + ", LateFee=" + rs.getBigDecimal("LateFee")
                            + ", IssuedDate=" + rs.getDate("IssuedDate");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean updateInvoice(int invoiceID, int rentalID,
                                 double totalAmount, double lateFee,
                                 LocalDate issuedDate) {

        String sql = "UPDATE Invoice SET RentalID = ?, TotalAmount = ?, LateFee = ?, IssuedDate = ? WHERE InvoiceID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, rentalID);
            ps.setDouble(2, totalAmount);
            ps.setDouble(3, lateFee);
            ps.setDate(4, Date.valueOf(issuedDate));
            ps.setInt(5, invoiceID);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteInvoice(int invoiceID) {

        String sql = "DELETE FROM Invoice WHERE InvoiceID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, invoiceID);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
