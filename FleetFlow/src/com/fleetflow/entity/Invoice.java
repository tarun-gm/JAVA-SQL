package com.fleetflow.entity;

import java.time.LocalDate;

public class Invoice {
    private int invoiceID;
    private Rental rental;
    private LocalDate issuedDate;
    private double totalAmount;
    private double lateFee;

    public Invoice() {
        this(0, null, LocalDate.now(), 0.0, 0.0);
    }

    public Invoice(int invoiceID, Rental rental, LocalDate issuedDate,
                   double totalAmount, double lateFee) {
        setInvoiceID(invoiceID);
        setRental(rental);
        setIssuedDate(issuedDate);
        setTotalAmount(totalAmount);
        setLateFee(lateFee);
    }

    public int getInvoiceID() { return invoiceID; }
    public void setInvoiceID(int invoiceID) {
        if (invoiceID < 0) throw new IllegalArgumentException("InvoiceID cannot be negative.");
        this.invoiceID = invoiceID;
    }

    public Rental getRental() { return rental; }
    public void setRental(Rental rental) { this.rental = rental; }

    public LocalDate getIssuedDate() { return issuedDate; }
    public void setIssuedDate(LocalDate issuedDate) {
        if (issuedDate == null) throw new IllegalArgumentException("Issued date is required.");
        this.issuedDate = issuedDate;
    }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) {
        if (totalAmount < 0) throw new IllegalArgumentException("Total amount cannot be negative.");
        this.totalAmount = totalAmount;
    }

    public double getLateFee() { return lateFee; }
    public void setLateFee(double lateFee) {
        if (lateFee < 0) throw new IllegalArgumentException("Late fee cannot be negative.");
        this.lateFee = lateFee;
    }
}
