
package com.fleetflow.dao;

import com.fleetflow.entity.*;
import com.fleetflow.util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RentalDAO {

    public boolean addRental(Rental rental) {
        String sql = "INSERT INTO Rental (VehicleID, CustomerID, StartDate, ExpectedReturnDate, ActualReturnDate, DailyRate) VALUES (?, ?, ?, ?, ?, ?)";

        Connection con = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, rental.getVehicle().getVehicleID());
                ps.setInt(2, rental.getCustomer().getCustomerID());
                ps.setDate(3, Date.valueOf(rental.getStartDate()));
                ps.setDate(4, Date.valueOf(rental.getExpectedReturnDate()));

                if (rental.getActualReturnDate() == null) {
                    ps.setNull(5, Types.DATE);
                } else {
                    ps.setDate(5, Date.valueOf(rental.getActualReturnDate()));
                }

                ps.setDouble(6, rental.getDailyRate());

                if (ps.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        rental.setRentalID(rs.getInt(1));
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE Vehicle SET Status = 'Unavailable' WHERE VehicleID = ?")) {
                ps.setInt(1, rental.getVehicle().getVehicleID());
                ps.executeUpdate();
            }

            con.commit();
            return true;

        } catch (SQLException e) {
            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (con != null) con.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public Rental getRentalById(int rentalID) {
        String sql = "SELECT * FROM Rental WHERE RentalID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, rentalID);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRental(rs, con);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Rental> getAllRentals() {
        List<Rental> rentals = new ArrayList<>();
        String sql = "SELECT * FROM Rental";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rentals.add(mapRental(rs, con));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return rentals;
    }

    public boolean updateRental(Rental rental) {
        String sql = "UPDATE Rental SET VehicleID = ?, CustomerID = ?, StartDate = ?, ExpectedReturnDate = ?, ActualReturnDate = ?, DailyRate = ? WHERE RentalID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, rental.getVehicle().getVehicleID());
            ps.setInt(2, rental.getCustomer().getCustomerID());
            ps.setDate(3, Date.valueOf(rental.getStartDate()));
            ps.setDate(4, Date.valueOf(rental.getExpectedReturnDate()));

            if (rental.getActualReturnDate() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, Date.valueOf(rental.getActualReturnDate()));
            }

            ps.setDouble(6, rental.getDailyRate());
            ps.setInt(7, rental.getRentalID());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean closeRental(int rentalID, LocalDate returnDate) {
        String sql = "UPDATE Rental SET ActualReturnDate = ? WHERE RentalID = ?";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            int vehicleID;

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT VehicleID FROM Rental WHERE RentalID = ?")) {
                ps.setInt(1, rentalID);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }
                    vehicleID = rs.getInt("VehicleID");
                }
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(returnDate));
                ps.setInt(2, rentalID);

                if (ps.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE Vehicle SET Status = 'Available' WHERE VehicleID = ?")) {
                ps.setInt(1, vehicleID);
                ps.executeUpdate();
            }

            con.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteRental(int rentalID) {
        String sql = "DELETE FROM Rental WHERE RentalID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, rentalID);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Rental mapRental(ResultSet rs, Connection con) throws SQLException {
        int vehicleID = rs.getInt("VehicleID");
        int customerID = rs.getInt("CustomerID");
        double dailyRate = rs.getDouble("DailyRate");

        Vehicle vehicle = null;
        Customer customer = null;

        String vehicleSql = "SELECT VehicleID, PlateNumber, Mileage, Status FROM Vehicle WHERE VehicleID = ?";

        try (PreparedStatement ps = con.prepareStatement(vehicleSql)) {
            ps.setInt(1, vehicleID);

            try (ResultSet vehicleRs = ps.executeQuery()) {
                if (vehicleRs.next()) {
                    vehicle = new Car(
                            vehicleRs.getInt("VehicleID"),
                            vehicleRs.getString("PlateNumber"),
                            vehicleRs.getInt("Mileage"),
                            vehicleRs.getString("Status"),
                            5,
                            dailyRate
                    );
                }
            }
        }

        String customerSql = "SELECT CustomerID, FirstName, LastName, LicenseNumber FROM Customer WHERE CustomerID = ?";

        try (PreparedStatement ps = con.prepareStatement(customerSql)) {
            ps.setInt(1, customerID);

            try (ResultSet customerRs = ps.executeQuery()) {
                if (customerRs.next()) {
                    customer = new Customer(
                            customerRs.getInt("CustomerID"),
                            customerRs.getString("FirstName"),
                            customerRs.getString("LastName"),
                            customerRs.getString("LicenseNumber")
                    );
                }
            }
        }

        if (vehicle == null || customer == null) {
            throw new SQLException("Rental vehicle or customer record was not found.");
        }

        Date actualDate = rs.getDate("ActualReturnDate");

        return new Rental(
                rs.getInt("RentalID"),
                vehicle,
                customer,
                rs.getDate("StartDate").toLocalDate(),
                rs.getDate("ExpectedReturnDate").toLocalDate(),
                actualDate == null ? null : actualDate.toLocalDate(),
                dailyRate
        );
    }
}
