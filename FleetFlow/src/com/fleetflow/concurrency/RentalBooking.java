
package com.fleetflow.concurrency;

public class RentalBooking {

    private boolean vehicleAvailable = true;

    public synchronized void bookVehicle(String customerName) {

        System.out.println(customerName + " is trying to book the vehicle.");

        if (vehicleAvailable) {
            System.out.println(customerName + " is booking the vehicle.");

            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            vehicleAvailable = false;

            System.out.println("Vehicle successfully booked by " + customerName);
        } else {
            System.out.println("Vehicle is not available for " + customerName);
        }
    }
}
