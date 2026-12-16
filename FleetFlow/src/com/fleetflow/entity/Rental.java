package com.fleetflow.entity;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Rental {
    private int rentalID;
    private Vehicle vehicle;
    private Customer customer;
    private LocalDate startDate;
    private LocalDate expectedReturnDate;
    private LocalDate actualReturnDate;
    private double dailyRate;

    public Rental() {
        this(0, new Car(), new Customer(), LocalDate.now(), LocalDate.now().plusDays(1), null, 0.0);
    }

    public Rental(int rentalID, Vehicle vehicle, Customer customer,
                  LocalDate startDate, LocalDate expectedReturnDate,
                  LocalDate actualReturnDate, double dailyRate) {
        setRentalID(rentalID);
        setVehicle(vehicle);
        setCustomer(customer);
        setStartDate(startDate);
        setExpectedReturnDate(expectedReturnDate);
        setActualReturnDate(actualReturnDate);
        setDailyRate(dailyRate);
        validateRentalPeriod();
    }

    private void validateRentalPeriod() {
        if (expectedReturnDate == null || startDate == null
                || !expectedReturnDate.isAfter(startDate)) {
            throw new IllegalArgumentException("Expected return date must be after start date.");
        }
    }

    public void closeRental(LocalDate returnDate) {
        if (returnDate == null || returnDate.isBefore(startDate))
            throw new IllegalArgumentException("Return date cannot be before start date.");
        actualReturnDate = returnDate;
        if (vehicle != null) vehicle.setStatus("Available");
    }

    public boolean isOverdue() {
        return actualReturnDate == null && expectedReturnDate.isBefore(LocalDate.now());
    }

    // The late-fee amount per day is supplied by the caller because the case study
    // does not prescribe a fixed late-fee formula.
    public double calculateLateFee(double lateFeePerDay) {
        if (lateFeePerDay < 0) throw new IllegalArgumentException("Late fee per day cannot be negative.");
        if (!isOverdue()) return 0.0;
        long overdueDays = ChronoUnit.DAYS.between(expectedReturnDate, LocalDate.now());
        return overdueDays * lateFeePerDay;
    }

    public int getRentalID() { return rentalID; }
    public void setRentalID(int rentalID) {
        if (rentalID < 0) throw new IllegalArgumentException("RentalID cannot be negative.");
        this.rentalID = rentalID;
    }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) {
        if (vehicle == null) throw new IllegalArgumentException("Rental requires a vehicle.");
        this.vehicle = vehicle;
    }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) {
        if (customer == null) throw new IllegalArgumentException("Rental requires a customer.");
        this.customer = customer;
    }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) {
        if (startDate == null) throw new IllegalArgumentException("Start date is required.");
        this.startDate = startDate;
    }

    public LocalDate getExpectedReturnDate() { return expectedReturnDate; }
    public void setExpectedReturnDate(LocalDate expectedReturnDate) {
        this.expectedReturnDate = expectedReturnDate;
        if (startDate != null) validateRentalPeriod();
    }

    public LocalDate getActualReturnDate() { return actualReturnDate; }
    public void setActualReturnDate(LocalDate actualReturnDate) { this.actualReturnDate = actualReturnDate; }

    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) {
        if (dailyRate < 0) throw new IllegalArgumentException("Daily rate cannot be negative.");
        this.dailyRate = dailyRate;
    }
}
