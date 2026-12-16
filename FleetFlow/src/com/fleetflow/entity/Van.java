
package com.fleetflow.entity;

public class Van extends Vehicle implements RateCalculable {
    private double cargoVolumeM3;
    private double dailyRate;

    public Van() {
        this(0, "VAN-DEFAULT", "Van", "", "", 0, 0, "Available", 8.0, 1200.00);
    }

    public Van(int vehicleID, String plateNumber, String category,
               String make, String model, int mileage, int branchID,
               String status, double cargoVolumeM3, double dailyRate) {
        super(vehicleID, plateNumber, category, make, model,
              mileage, branchID, status);
        setCargoVolumeM3(cargoVolumeM3);
        setDailyRate(dailyRate);
    }

    public double getCargoVolumeM3() { return cargoVolumeM3; }

    public void setCargoVolumeM3(double cargoVolumeM3) {
        if (cargoVolumeM3 <= 0)
            throw new IllegalArgumentException("Cargo volume must be positive.");
        this.cargoVolumeM3 = cargoVolumeM3;
    }

    public void setDailyRate(double dailyRate) {
        if (dailyRate < 0)
            throw new IllegalArgumentException("Daily rate cannot be negative.");
        this.dailyRate = dailyRate;
    }
public Van(int vehicleID, String plateNumber, int mileage,
           String status, double cargoVolumeM3, double dailyRate) {
    this(vehicleID, plateNumber, "Van", "", "", mileage, 0,
         status, cargoVolumeM3, dailyRate);
}

    @Override
    public double calculateDailyRate() {
        return dailyRate;
    }
}
