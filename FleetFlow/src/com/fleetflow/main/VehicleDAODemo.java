package com.fleetflow.main;

import com.fleetflow.dao.VehicleDAO;
import com.fleetflow.entity.Vehicle;
import com.fleetflow.util.DBConnection;

/** Safe read-only DAO smoke test. Does not insert, update, or delete user data. */
public class VehicleDAODemo {
    public static void main(String[] args) {
        VehicleDAO dao = new VehicleDAO();
        try {
            System.out.println("===== FLEETFLOW VEHICLE DAO CHECK =====");
            for (Vehicle vehicle : dao.viewAllVehicles()) {
                System.out.println(vehicle);
            }
            Vehicle vehicle = dao.searchVehicleById(1);
            System.out.println(vehicle == null ? "Vehicle ID 1 not found." : vehicle);
        } catch (Exception e) {
            System.err.println("Vehicle DAO check failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection();
        }
    }
}
