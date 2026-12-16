
package com.fleetflow.entity;

public class Car extends Vehicle implements RateCalculable {
    private int seatingCapacity;
    private double dailyRate;

    public Car() {
        this(0, "CAR-DEFAULT", "Car", "", "", 0, 0, "Available", 5, 800.00);
    }

    public Car(int vehicleID, String plateNumber, String category,
               String make, String model, int mileage, int branchID,
               String status, int seatingCapacity, double dailyRate) {
        super(vehicleID, plateNumber, category, make, model,
              mileage, branchID, status);
        setSeatingCapacity(seatingCapacity);
        setDailyRate(dailyRate);
    }

    public int getSeatingCapacity() { return seatingCapacity; }

    public void setSeatingCapacity(int seatingCapacity) {
        if (seatingCapacity <= 0)
            throw new IllegalArgumentException("Seating capacity must be positive.");
        this.seatingCapacity = seatingCapacity;
    }

    public void setDailyRate(double dailyRate) {
        if (dailyRate < 0)
            throw new IllegalArgumentException("Daily rate cannot be negative.");
        this.dailyRate = dailyRate;
    }
public Car(int vehicleID, String plateNumber, int mileage,
           String status, int seatingCapacity, double dailyRate) {
    this(vehicleID, plateNumber, "Car", "", "", mileage, 0,
         status, seatingCapacity, dailyRate);
}

    @Override
    public double calculateDailyRate() {
        return dailyRate;
    }
}
