
package com.fleetflow.main;

import com.fleetflow.dao.VehicleDAO;
import com.fleetflow.entity.*;
import com.fleetflow.util.DBConnection;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class MainModule {

    private static final Scanner sc = new Scanner(System.in);
    private static final VehicleDAO vehicleDAO = new VehicleDAO();

    public static void main(String[] args) {

        System.out.println("====================================");
        System.out.println("       FLEETFLOW MANAGEMENT");
        System.out.println("====================================");

        try {
            boolean running = true;

            while (running) {
                System.out.println("\n1. Vehicle Management");
                System.out.println("2. Exit");
                System.out.print("Enter choice: ");

                int choice = readInt();

                switch (choice) {
                    case 1 -> vehicleMenu();
                    case 2 -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            }

        } catch (Exception e) {
            System.out.println("Application error: " + e.getMessage());
        } finally {
            DBConnection.closeConnection();
            sc.close();
        }

        System.out.println("FleetFlow application closed.");
    }

    private static void vehicleMenu() {
        boolean back = false;

        while (!back) {
            System.out.println("\n------ VEHICLE MANAGEMENT ------");
            System.out.println("1. Add Vehicle");
            System.out.println("2. View All Vehicles");
            System.out.println("3. Search Vehicle");
            System.out.println("4. Update Vehicle");
            System.out.println("5. Delete Vehicle");
            System.out.println("6. Back");

            System.out.print("Enter choice: ");
            int choice = readInt();

            try {
                switch (choice) {
                    case 1 -> addVehicle();
                    case 2 -> viewVehicles();
                    case 3 -> searchVehicle();
                    case 4 -> updateVehicle();
                    case 5 -> deleteVehicle();
                    case 6 -> back = true;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException | IllegalArgumentException e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private static void addVehicle() throws SQLException {
        System.out.print("Plate number: ");
        String plate = sc.nextLine();

        System.out.print("Category (Car/Van): ");
        String category = sc.nextLine();

        System.out.print("Make: ");
        String make = sc.nextLine();

        System.out.print("Model: ");
        String model = sc.nextLine();

        System.out.print("Mileage: ");
        int mileage = readInt();

        System.out.print("Branch ID: ");
        int branch = readInt();

        System.out.print("Status: ");
        String status = sc.nextLine();

        Vehicle vehicle;

        if (category.equalsIgnoreCase("Car")) {
            vehicle = new Car(0, plate, category, make, model,
                    mileage, branch, status, 5, 800.0);
        } else if (category.equalsIgnoreCase("Van")) {
            vehicle = new Van(0, plate, category, make, model,
                    mileage, branch, status, 8.0, 1200.0);
        } else {
            System.out.println("Category must be Car or Van.");
            return;
        }

        vehicleDAO.addVehicle(vehicle);
        System.out.println("Vehicle added successfully!");
    }

    private static void viewVehicles() throws SQLException {
        List<Vehicle> vehicles = vehicleDAO.viewAllVehicles();

        System.out.println("\n------ VEHICLE LIST ------");

        if (vehicles.isEmpty()) {
            System.out.println("No vehicles found.");
            return;
        }

        for (Vehicle vehicle : vehicles) {
            System.out.println(vehicle);
        }
    }

    private static void searchVehicle() throws SQLException {
        System.out.print("Enter Vehicle ID: ");
        int id = readInt();

        Vehicle vehicle = vehicleDAO.searchVehicleById(id);

        if (vehicle == null) {
            System.out.println("Vehicle not found.");
        } else {
            System.out.println(vehicle);
        }
    }

    private static void updateVehicle() throws SQLException {
        System.out.print("Enter Vehicle ID: ");
        int id = readInt();

        Vehicle vehicle = vehicleDAO.searchVehicleById(id);

        if (vehicle == null) {
            System.out.println("Vehicle not found.");
            return;
        }

        System.out.println("Current details: " + vehicle);

        System.out.print("New plate number: ");
        vehicle.setPlateNumber(sc.nextLine());

        System.out.print("New make: ");
        vehicle.setMake(sc.nextLine());

        System.out.print("New model: ");
        vehicle.setModel(sc.nextLine());

        System.out.print("New status: ");
        vehicle.setStatus(sc.nextLine());

        vehicleDAO.updateVehicle(vehicle);
        System.out.println("Vehicle updated successfully!");
    }

    private static void deleteVehicle() throws SQLException {
        System.out.print("Enter Vehicle ID to delete: ");
        int id = readInt();

        Vehicle vehicle = vehicleDAO.searchVehicleById(id);

        if (vehicle == null) {
            System.out.println("Vehicle not found.");
            return;
        }

        System.out.println("Vehicle: " + vehicle);
        System.out.print("Confirm deletion? (yes/no): ");

        String confirmation = sc.nextLine();

        if (confirmation.equalsIgnoreCase("yes")) {
            vehicleDAO.deleteVehicle(id);
            System.out.println("Vehicle deleted successfully!");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private static int readInt() {
        while (true) {
            try {
                int value = Integer.parseInt(sc.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }
}
