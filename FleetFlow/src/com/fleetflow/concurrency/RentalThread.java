
package com.fleetflow.concurrency;

public class RentalThread extends Thread {

    private RentalBooking booking;
    private String customerName;

    public RentalThread(RentalBooking booking, String customerName) {
        this.booking = booking;
        this.customerName = customerName;
    }

    @Override
    public void run() {
        booking.bookVehicle(customerName);
    }
}
