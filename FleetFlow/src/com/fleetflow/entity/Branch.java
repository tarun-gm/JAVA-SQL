package com.fleetflow.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Branch {
    private int branchID;
    private String branchName;
    private final List<Vehicle> fleet;

    public Branch() {
        this(0, "New Branch");
    }

    public Branch(int branchID, String branchName) {
        setBranchID(branchID);
        setBranchName(branchName);
        this.fleet = new ArrayList<>();
    }

    public List<Vehicle> getAvailableVehicles() {
        List<Vehicle> available = new ArrayList<>();
        for (Vehicle vehicle : fleet) {
            if ("Available".equalsIgnoreCase(vehicle.getStatus())) {
                available.add(vehicle);
            }
        }
        return Collections.unmodifiableList(available);
    }

    public void addVehicle(Vehicle vehicle) {
        if (vehicle == null) throw new IllegalArgumentException("Vehicle cannot be null.");
        if (fleet.contains(vehicle)) return;
        fleet.add(vehicle);
    }

    public void transferVehicle(Vehicle vehicle, Branch toBranch) {
        if (vehicle == null || toBranch == null)
            throw new IllegalArgumentException("Vehicle and destination branch are required.");
        if (toBranch == this) throw new IllegalArgumentException("Destination must be another branch.");
        if (!fleet.contains(vehicle))
            throw new IllegalArgumentException("Vehicle does not belong to this branch.");
        if ("Rented".equalsIgnoreCase(vehicle.getStatus()))
            throw new IllegalStateException("A vehicle on an open rental cannot be transferred.");
        fleet.remove(vehicle);
        toBranch.addVehicle(vehicle);
    }

    public int getBranchID() { return branchID; }
    public void setBranchID(int branchID) {
        if (branchID < 0) throw new IllegalArgumentException("BranchID cannot be negative.");
        this.branchID = branchID;
    }

    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) {
        if (branchName == null || branchName.isBlank())
            throw new IllegalArgumentException("Branch name cannot be blank.");
        this.branchName = branchName.trim();
    }

    public List<Vehicle> getFleet() { return Collections.unmodifiableList(fleet); }
}
