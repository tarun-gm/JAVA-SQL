
package com.fleetflow.dao;

import com.fleetflow.entity.Vehicle;
import com.fleetflow.util.DBConnection;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class VehicleService implements IVehicleService {

    private static Connection connection;
    private final VehicleDAO vehicleDAO;

    public VehicleService() {
        connection = DBConnection.getConnection();
        vehicleDAO = new VehicleDAO();
    }

    @Override
    public Vehicle getVehicleById(int vehicleId) {
        try {
            Vehicle vehicle = vehicleDAO.searchVehicleById(vehicleId);

            if (vehicle == null) {
                throw new RuntimeException("Vehicle not found: " + vehicleId);
            }

            return vehicle;
        } catch (SQLException e) {
            throw new RuntimeException("Unable to retrieve vehicle.", e);
        }
    }

    @Override
    public List<Vehicle> getAllVehicles() {
        try {
            return vehicleDAO.viewAllVehicles();
        } catch (SQLException e) {
            throw new RuntimeException("Unable to retrieve vehicles.", e);
        }
    }

    @Override
    public void addVehicle(Vehicle vehicleData) {
        try {
            vehicleDAO.addVehicle(vehicleData);
        } catch (SQLException e) {
            throw new RuntimeException("Unable to add vehicle.", e);
        }
    }

    @Override
    public void updateVehicle(Vehicle vehicleData) {
        try {
            vehicleDAO.updateVehicle(vehicleData);
        } catch (SQLException e) {
            throw new RuntimeException("Unable to update vehicle.", e);
        }
    }

    @Override
    public void deleteVehicle(int vehicleId) {
        try {
            vehicleDAO.deleteVehicle(vehicleId);
        } catch (SQLException e) {
            throw new RuntimeException("Unable to delete vehicle.", e);
        }
    }

    @Override
    public void markUnavailable(int vehicleId) {
        try {
            getVehicleById(vehicleId);
            vehicleDAO.markUnavailable(vehicleId);
        } catch (SQLException e) {
            throw new RuntimeException("Unable to change vehicle status.", e);
        }
    }

    @Override
    public void recordMileage(int vehicleId, int km) {
        try {
            vehicleDAO.recordMileage(vehicleId, km);
        } catch (SQLException e) {
            throw new RuntimeException("Unable to record mileage.", e);
        }
    }
}
