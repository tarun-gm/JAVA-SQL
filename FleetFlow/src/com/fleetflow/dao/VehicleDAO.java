
package com.fleetflow.dao;

import com.fleetflow.entity.*;
import com.fleetflow.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {

    public void addVehicle(Vehicle vehicle) throws SQLException {
        String sql = "INSERT INTO Vehicle (PlateNumber, Category, Make, Model, Mileage, BranchID, Status) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, vehicle.getPlateNumber());
            ps.setString(2, vehicle.getCategory());
            ps.setString(3, vehicle.getMake());
            ps.setString(4, vehicle.getModel());
            ps.setInt(5, vehicle.getMileage());
            ps.setInt(6, vehicle.getBranchID());
            ps.setString(7, vehicle.getStatus());
            ps.executeUpdate();
        }
    }

    public List<Vehicle> viewAllVehicles() throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM Vehicle";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                vehicles.add(mapVehicle(rs));
            }
        }

        return vehicles;
    }

    public Vehicle searchVehicleById(int vehicleId) throws SQLException {
        String sql = "SELECT * FROM Vehicle WHERE VehicleID = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, vehicleId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapVehicle(rs);
                }
            }
        }

        return null;
    }

    public void updateVehicle(Vehicle vehicle) throws SQLException {
        String sql = "UPDATE Vehicle SET PlateNumber=?, Category=?, Make=?, Model=?, Mileage=?, BranchID=?, Status=? WHERE VehicleID=?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, vehicle.getPlateNumber());
            ps.setString(2, vehicle.getCategory());
            ps.setString(3, vehicle.getMake());
            ps.setString(4, vehicle.getModel());
            ps.setInt(5, vehicle.getMileage());
            ps.setInt(6, vehicle.getBranchID());
            ps.setString(7, vehicle.getStatus());
            ps.setInt(8, vehicle.getVehicleID());

            ps.executeUpdate();
        }
    }

    public void deleteVehicle(int vehicleId) throws SQLException {
        String sql = "DELETE FROM Vehicle WHERE VehicleID = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            ps.executeUpdate();
        }
    }

    public void markUnavailable(int vehicleId) throws SQLException {
        String sql = "UPDATE Vehicle SET Status = 'Unavailable' WHERE VehicleID = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            ps.executeUpdate();
        }
    }

    public void recordMileage(int vehicleId, int km) throws SQLException {
        Vehicle vehicle = searchVehicleById(vehicleId);

        if (vehicle == null) {
            throw new SQLException("Vehicle not found: " + vehicleId);
        }

        vehicle.recordMileage(km);

        String sql = "UPDATE Vehicle SET Mileage = ? WHERE VehicleID = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, vehicle.getMileage());
            ps.setInt(2, vehicleId);
            ps.executeUpdate();
        }
    }

    private Vehicle mapVehicle(ResultSet rs) throws SQLException {
        int id = rs.getInt("VehicleID");
        String plate = rs.getString("PlateNumber");
        String category = rs.getString("Category");
        String make = rs.getString("Make");
        String model = rs.getString("Model");
        int mileage = rs.getInt("Mileage");
        int branchID = rs.getInt("BranchID");
        String status = rs.getString("Status");

        if (category != null && category.equalsIgnoreCase("Van")) {
            return new Van(id, plate, category, make, model,
                    mileage, branchID, status, 8.0, 1200.00);
        }

        if (category != null && category.equalsIgnoreCase("Car")) {
            return new Car(id, plate, category, make, model,
                    mileage, branchID, status, 5, 800.00);
        }

        throw new SQLException("Unsupported vehicle category: " + category);
    }
}
