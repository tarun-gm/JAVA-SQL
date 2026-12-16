package com.fleetflow.entity;

public class Customer {
    private int customerID;
    private String firstName;
    private String lastName;
    private String licenseNumber;

    public Customer() {
        this(0, "Unknown", "Customer", "TEMP-LICENSE");
    }

    public Customer(int customerID, String firstName, String lastName, String licenseNumber) {
        setCustomerID(customerID);
        setFirstName(firstName);
        setLastName(lastName);
        setLicenseNumber(licenseNumber);
    }

    public boolean validateLicense() {
        return licenseNumber != null && !licenseNumber.isBlank();
    }

    public int getCustomerID() { return customerID; }
    public void setCustomerID(int customerID) {
        if (customerID < 0) throw new IllegalArgumentException("CustomerID cannot be negative.");
        this.customerID = customerID;
    }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) {
        if (firstName == null || firstName.isBlank())
            throw new IllegalArgumentException("First name cannot be blank.");
        this.firstName = firstName.trim();
    }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) {
        if (lastName == null || lastName.isBlank())
            throw new IllegalArgumentException("Last name cannot be blank.");
        this.lastName = lastName.trim();
    }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) {
        if (licenseNumber == null || licenseNumber.isBlank())
            throw new IllegalArgumentException("License number cannot be blank.");
        this.licenseNumber = licenseNumber.trim();
    }
}
