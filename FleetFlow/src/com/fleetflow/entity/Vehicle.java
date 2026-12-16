
package com.fleetflow.entity;

public abstract class Vehicle {
    private int vehicleID;
    private String plateNumber;
    private String category;
    private String make;
    private String model;
    private int mileage;
    private int branchID;
    private String status;

    public Vehicle() {
        this(0, "DEFAULT-PLATE", "", "", "", 0, 0, "Available");
    }

    public Vehicle(int vehicleID, String plateNumber, String category,
                   String make, String model, int mileage,
                   int branchID, String status) {
        setVehicleID(vehicleID);
        setPlateNumber(plateNumber);
        setCategory(category);
        setMake(make);
        setModel(model);
        setMileage(mileage);
        setBranchID(branchID);
        setStatus(status);
    }

    public void markUnavailable() {
        this.status = "Unavailable";
    }

    public void recordMileage(int km) {
        if (km < mileage)
            throw new IllegalArgumentException("Mileage cannot decrease.");
        mileage = km;
    }

    public int getVehicleID() { return vehicleID; }
    public void setVehicleID(int vehicleID) {
        if (vehicleID < 0) throw new IllegalArgumentException("VehicleID cannot be negative.");
        this.vehicleID = vehicleID;
    }

    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) {
        if (plateNumber == null || plateNumber.isBlank())
            throw new IllegalArgumentException("Plate number cannot be blank.");
        this.plateNumber = plateNumber.trim();
    }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getMake() { return make; }
    public void setMake(String make) { this.make = make; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public int getMileage() { return mileage; }
    public void setMileage(int mileage) {
        if (mileage < this.mileage)
            throw new IllegalArgumentException("Mileage cannot decrease.");
        if (mileage < 0)
            throw new IllegalArgumentException("Mileage cannot be negative.");
        this.mileage = mileage;
    }

    public int getBranchID() { return branchID; }
    public void setBranchID(int branchID) {
        if (branchID < 0) throw new IllegalArgumentException("BranchID cannot be negative.");
        this.branchID = branchID;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) {
        if (status == null || status.isBlank())
            throw new IllegalArgumentException("Status cannot be blank.");
        this.status = status.trim();
    }

    public abstract double calculateDailyRate();

    @Override
    public String toString() {
        return "VehicleID=" + vehicleID
                + ", Plate=" + plateNumber
                + ", Category=" + category
                + ", Make=" + make
                + ", Model=" + model
                + ", Mileage=" + mileage
                + ", BranchID=" + branchID
                + ", Status=" + status;
    }
}
