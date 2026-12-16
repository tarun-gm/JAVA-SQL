package com.fleetflow.entity;

import java.time.LocalDate;

public class MaintenanceLog {
    private int logID;
    private Vehicle vehicle;
    private LocalDate serviceDate;
    private double cost;

    public MaintenanceLog() {
        this(0, new Car(), LocalDate.now(), 0.0);
    }

    public MaintenanceLog(int logID, Vehicle vehicle, LocalDate serviceDate, double cost) {
        setLogID(logID);
        setVehicle(vehicle);
        setServiceDate(serviceDate);
        setCost(cost);
    }

    public void schedule() {
        if (vehicle == null) throw new IllegalStateException("A vehicle is required for maintenance.");
        vehicle.markUnavailable();
    }

    public int getLogID() { return logID; }
    public void setLogID(int logID) {
        if (logID < 0) throw new IllegalArgumentException("LogID cannot be negative.");
        this.logID = logID;
    }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) {
        if (vehicle == null) throw new IllegalArgumentException("Maintenance log requires a vehicle.");
        this.vehicle = vehicle;
    }

    public LocalDate getServiceDate() { return serviceDate; }
    public void setServiceDate(LocalDate serviceDate) {
        if (serviceDate == null) throw new IllegalArgumentException("Service date is required.");
        this.serviceDate = serviceDate;
    }

    public double getCost() { return cost; }
    public void setCost(double cost) {
        if (cost < 0) throw new IllegalArgumentException("Maintenance cost cannot be negative.");
        this.cost = cost;
    }
}
