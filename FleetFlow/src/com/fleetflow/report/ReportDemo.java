
package com.fleetflow.report;

import com.fleetflow.entity.*;
import java.time.LocalDate;
import java.util.*;

public class ReportDemo {

    public static void main(String[] args) {

        System.out.println("===== FLEETFLOW SPRINT 3 REPORTS =====");

        // 1. Create vehicles
        Car car1 = new Car(1, "TN01AB1001", 5000, "Available", 5, 800);
        Car car2 = new Car(2, "TN01AB1002", 6000, "Available", 5, 800);
        Van van1 = new Van(3, "TN01CD2001", 12000, "Available", 8, 1200);

        // 2. Create customers
        Customer c1 = new Customer(1, "Tarun", "G", "LIC001");
        Customer c2 = new Customer(2, "Karthik", "S", "LIC002");

        // 3. Create branches
        Branch b1 = new Branch(1, "Chennai");
        Branch b2 = new Branch(2, "Bangalore");

        b1.addVehicle(car1);
        b1.addVehicle(car2);
        b2.addVehicle(van1);

        // 4. Create rentals
        LocalDate today = LocalDate.now();

        Rental r1 = new Rental(1, car1, c1,
                today.minusDays(10), today.minusDays(5),
                today.minusDays(4), 800);

        Rental r2 = new Rental(2, car1, c2,
                today.minusDays(3), today.plusDays(2),
                null, 800);

        Rental r3 = new Rental(3, van1, c1,
                today.minusDays(10), today.minusDays(2),
                null, 1200);

        List<Rental> rentals = Arrays.asList(r1, r2, r3);

        // 5. Create invoices
        Invoice i1 = new Invoice(1, r1, today, 4000, 0);
        Invoice i2 = new Invoice(2, r2, today, 2400, 0);

        List<Invoice> invoices = Arrays.asList(i1, i2);

        // 6. Report 1: Most rented vehicles
        System.out.println("\n1. MOST RENTED VEHICLES");
        ReportGenerator.getMostRentedVehicles(rentals, 5)
                .forEach((v, count) ->
                        System.out.println(v.getPlateNumber() + " : " + count));

        // 7. Report 2: Overdue rentals
        System.out.println("\n2. OVERDUE RENTALS");
        ReportGenerator.getOverdueRentals(rentals)
                .forEach(r ->
                        System.out.println("Rental ID: " + r.getRentalID()));

        // 8. Report 3: Monthly revenue by branch
        System.out.println("\n3. MONTHLY REVENUE BY BRANCH");
        ReportGenerator.getMonthlyRevenueByBranch(
                invoices, Arrays.asList(b1, b2))
                .forEach((branch, revenue) ->
                        System.out.println(branch + " : " + revenue));

        // 9. Report 4: Average rental duration
        System.out.println("\n4. AVERAGE RENTAL DURATION");
        ReportGenerator.getAverageRentalDurationByCategory(rentals)
                .forEach((category, days) ->
                        System.out.println(category + " : " + days + " days"));

        // 10. Report 5: Vehicles due for maintenance
        System.out.println("\n5. VEHICLES DUE FOR MAINTENANCE");

        Map<Integer, Integer> serviceMileage = new HashMap<>();
        serviceMileage.put(1, 3000);
        serviceMileage.put(2, 5500);
        serviceMileage.put(3, 11000);

        ReportGenerator.getVehiclesDueForMaintenance(
                Arrays.asList(car1, car2, van1),
                serviceMileage, 1000)
                .forEach(v ->
                        System.out.println(v.getPlateNumber()));

        // 11. Report 6: Top spending customers
        System.out.println("\n6. TOP SPENDING CUSTOMERS");
        ReportGenerator.getTopSpendingCustomers(invoices, 5)
                .forEach((customer, amount) ->
                        System.out.println(
                                customer.getFirstName() + " : " + amount));

        System.out.println("\n===== ALL REPORTS COMPLETED =====");
    }
}
