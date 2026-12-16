
package com.fleetflow.concurrency;

public class ConcurrencyDemo {

    public static void main(String[] args) {

        System.out.println("===== FLEETFLOW CONCURRENCY DEMO =====");

        RentalBooking booking = new RentalBooking();

        RentalThread customer1 =
                new RentalThread(booking, "Tarun");

        RentalThread customer2 =
                new RentalThread(booking, "Karthik");

        customer1.start();
        customer2.start();

        try {
            customer1.join();
            customer2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main thread interrupted.");
        }

        System.out.println("===== BOOKING PROCESS COMPLETED =====");
    }
}
