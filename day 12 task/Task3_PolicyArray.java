package com.insurance.policy.task3;

import java.util.regex.Pattern;

public class Task3_PolicyArray {

    public static void main(String[] args) {
        Policy[] policies = new Policy[8];
        policies[0] = new MotorPolicy("MOT-100231", "Ravi Kumar", 850000, 7);
        policies[1] = new MotorPolicy("MOT-100232", "Sandeep Rao", 1200000, 2);
        policies[2] = new MotorPolicy("MOT-100233", "Farah Khan", 450000, 12);
        policies[3] = new HealthPolicy("HLT-200415", "Meena Iyer", 1000000, 47, false);
        policies[4] = new HealthPolicy("HLT-200416", "Kiran Patel", 500000, 29, false);
        policies[5] = new HealthPolicy("HLT-200417", "Joseph Mathew", 750000, 52, true);
        policies[6] = new TravelPolicy("TRV-300782", "Arun Das", 500000, 10, true);
        policies[7] = new TravelPolicy("TRV-300783", "Lakshmi Nair", 200000, 5, false);

        policies[0].moveTo(PolicyStatus.ACTIVE);
        policies[1].moveTo(PolicyStatus.ACTIVE);
        policies[3].moveTo(PolicyStatus.ACTIVE);
        policies[5].moveTo(PolicyStatus.ACTIVE);
        policies[5].moveTo(PolicyStatus.LAPSED);
        policies[6].moveTo(PolicyStatus.ACTIVE);
        policies[7].moveTo(PolicyStatus.CANCELLED);

        System.out.printf("%-11s %-14s %-16s %-10s %12s%n", "Number", "Type", "Holder", "Status", "Premium");
        double total = 0;
        for (Policy p : policies) {
            System.out.println(p.report());
            total += p.calculatePremium();
        }
        System.out.printf("%nTotal premium for %d policies: %,.2f%n", policies.length, total);
    }
}

enum PolicyStatus {
    DRAFT("Draft"), ACTIVE("Active"), LAPSED("Lapsed"), CANCELLED("Cancelled");

    private final String label;

    PolicyStatus(String label) {
        this.label = label;
    }

    boolean canMoveTo(PolicyStatus next) {
        return switch (this) {
            case DRAFT -> next == ACTIVE || next == CANCELLED;
            case ACTIVE -> next == LAPSED || next == CANCELLED;
            case LAPSED -> next == ACTIVE || next == CANCELLED;
            case CANCELLED -> false;
        };
    }

    @Override
    public String toString() {
        return label;
    }
}

interface Reportable {
    String report();
}

abstract class Policy implements Reportable {

    private static final Pattern NUMBER_FORMAT = Pattern.compile("[A-Z]{3}-\\d{6}");

    private final String policyNumber;
    private final String holderName;
    private final double sumInsured;
    private PolicyStatus status = PolicyStatus.DRAFT;

    Policy(String policyNumber, String holderName, double sumInsured) {
        if (policyNumber == null || !NUMBER_FORMAT.matcher(policyNumber).matches()) {
            throw new IllegalArgumentException("Invalid policy number: " + policyNumber);
        }
        if (holderName == null || holderName.isBlank()) {
            throw new IllegalArgumentException("Holder name is required");
        }
        if (sumInsured <= 0) {
            throw new IllegalArgumentException("Sum insured must be positive");
        }
        this.policyNumber = policyNumber;
        this.holderName = holderName;
        this.sumInsured = sumInsured;
    }

    String getPolicyNumber() {
        return policyNumber;
    }

    String getHolderName() {
        return holderName;
    }

    double getSumInsured() {
        return sumInsured;
    }

    PolicyStatus getStatus() {
        return status;
    }

    void moveTo(PolicyStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException(status + " -> " + next + " is not allowed");
        }
        status = next;
    }

    abstract double calculatePremium();

    @Override
    public String report() {
        return String.format("%-11s %-14s %-16s %-10s %,12.2f",
                policyNumber, getClass().getSimpleName(), holderName, status, calculatePremium());
    }
}

class MotorPolicy extends Policy {

    private final int vehicleAge;

    MotorPolicy(String policyNumber, String holderName, double vehicleValue, int vehicleAge) {
        super(policyNumber, holderName, vehicleValue);
        this.vehicleAge = vehicleAge;
    }

    @Override
    double calculatePremium() {
        double premium = getSumInsured() * 0.025;
        if (vehicleAge > 10) {
            premium *= 1.20;
        } else if (vehicleAge > 5) {
            premium *= 1.10;
        }
        return premium;
    }
}

class HealthPolicy extends Policy {

    private final int age;
    private final boolean smoker;

    HealthPolicy(String policyNumber, String holderName, double sumInsured, int age, boolean smoker) {
        super(policyNumber, holderName, sumInsured);
        this.age = age;
        this.smoker = smoker;
    }

    @Override
    double calculatePremium() {
        double premium = 5000 + getSumInsured() * 0.004;
        if (age >= 45) {
            premium *= 1.35;
        } else if (age >= 30) {
            premium *= 1.15;
        }
        if (smoker) {
            premium *= 1.25;
        }
        return premium;
    }
}

class TravelPolicy extends Policy {

    private final int days;
    private final boolean international;

    TravelPolicy(String policyNumber, String holderName, double sumInsured, int days, boolean international) {
        super(policyNumber, holderName, sumInsured);
        this.days = days;
        this.international = international;
    }

    @Override
    double calculatePremium() {
        double perDay = international ? 900 : 300;
        return days * perDay + getSumInsured() * 0.002;
    }
}
