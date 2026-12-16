
package com.fleetflow.report;

import com.fleetflow.entity.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class ReportGenerator {

    // 1. Get Most Rented Vehicles
    public static Map<Vehicle, Long> getMostRentedVehicles(List<Rental> rentals, int topN) {

        if (rentals == null || rentals.isEmpty() || topN <= 0)
            return Collections.emptyMap();

        return rentals.stream()
                .filter(r -> r != null && r.getVehicle() != null)
                .collect(Collectors.groupingBy(Rental::getVehicle, Collectors.counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<Vehicle, Long>comparingByValue().reversed())
                .limit(topN)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    // 2. Get Overdue Rentals
    public static List<Rental> getOverdueRentals(List<Rental> rentals) {

        if (rentals == null || rentals.isEmpty())
            return Collections.emptyList();

        return rentals.stream()
                .filter(r -> r != null)
                .filter(r -> r.getActualReturnDate() == null)
                .filter(r -> r.getExpectedReturnDate().isBefore(LocalDate.now()))
                .collect(Collectors.toList());
    }

    // 3. Get Monthly Revenue By Branch
    public static Map<String, Double> getMonthlyRevenueByBranch(
            List<Invoice> invoices, List<Branch> branches) {

        if (invoices == null || invoices.isEmpty())
            return Collections.emptyMap();

        Map<Integer, String> branchMap = new HashMap<>();

        if (branches != null) {
            for (Branch branch : branches) {
                for (Vehicle vehicle : branch.getFleet()) {
                    branchMap.put(vehicle.getVehicleID(), branch.getBranchName());
                }
            }
        }

        return invoices.stream()
                .filter(i -> i != null && i.getRental() != null)
                .filter(i -> i.getRental().getVehicle() != null)
                .filter(i -> i.getIssuedDate() != null)
                .collect(Collectors.groupingBy(
                        i -> branchMap.getOrDefault(
                                i.getRental().getVehicle().getVehicleID(),
                                "Unassigned"
                        ) + " - " + YearMonth.from(i.getIssuedDate()),
                        LinkedHashMap::new,
                        Collectors.summingDouble(Invoice::getTotalAmount)
                ));
    }

    // 4. Get Average Rental Duration By Category
    public static Map<String, Double> getAverageRentalDurationByCategory(
            List<Rental> rentals) {

        if (rentals == null || rentals.isEmpty())
            return Collections.emptyMap();

        return rentals.stream()
                .filter(r -> r != null)
                .filter(r -> r.getVehicle() != null)
                .filter(r -> r.getStartDate() != null)
                .filter(r -> r.getActualReturnDate() != null)
                .collect(Collectors.groupingBy(
                        r -> r.getVehicle() instanceof Car ? "Car" :
                             r.getVehicle() instanceof Van ? "Van" : "Other",
                        Collectors.averagingLong(
                                r -> ChronoUnit.DAYS.between(
                                        r.getStartDate(),
                                        r.getActualReturnDate()
                                )
                        )
                ));
    }

    // 5. Get Vehicles Due For Maintenance
    public static List<Vehicle> getVehiclesDueForMaintenance(
            List<Vehicle> fleet,
            Map<Integer, Integer> lastServiceMileage,
            int mileageThreshold) {

        if (mileageThreshold < 0)
            throw new IllegalArgumentException("Threshold cannot be negative.");

        if (fleet == null || fleet.isEmpty() || lastServiceMileage == null)
            return Collections.emptyList();

        return fleet.stream()
                .filter(v -> v != null)
                .filter(v -> lastServiceMileage.containsKey(v.getVehicleID()))
                .filter(v -> v.getMileage() -
                        lastServiceMileage.get(v.getVehicleID()) >= mileageThreshold)
                .collect(Collectors.toList());
    }

    // 6. Get Top Spending Customers
    public static Map<Customer, Double> getTopSpendingCustomers(
            List<Invoice> invoices, int topN) {

        if (invoices == null || invoices.isEmpty() || topN <= 0)
            return Collections.emptyMap();

        return invoices.stream()
                .filter(i -> i != null && i.getRental() != null)
                .filter(i -> i.getRental().getCustomer() != null)
                .collect(Collectors.groupingBy(
                        i -> i.getRental().getCustomer(),
                        Collectors.summingDouble(Invoice::getTotalAmount)
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<Customer, Double>comparingByValue().reversed())
                .limit(topN)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }
}
