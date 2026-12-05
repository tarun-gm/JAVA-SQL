package com.insurance.policy.task1;

public class Task1_PolicyStatus {

    public static void main(String[] args) {
        var policy = new Policy("MOT-100231", "Ravi Kumar");
        System.out.println(policy);

        policy.moveTo(PolicyStatus.ACTIVE);
        System.out.println(policy);

        policy.moveTo(PolicyStatus.LAPSED);
        System.out.println(policy);

        policy.moveTo(PolicyStatus.CANCELLED);
        System.out.println(policy);

        try {
            policy.moveTo(PolicyStatus.ACTIVE);
        } catch (IllegalStateException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        for (var s : PolicyStatus.values()) {
            System.out.println(s.name() + " -> " + s);
        }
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

class Policy {

    private final String policyNumber;
    private final String holderName;
    private PolicyStatus status = PolicyStatus.DRAFT;

    Policy(String policyNumber, String holderName) {
        this.policyNumber = policyNumber;
        this.holderName = holderName;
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

    @Override
    public String toString() {
        return policyNumber + "  " + holderName + "  " + status;
    }
}
