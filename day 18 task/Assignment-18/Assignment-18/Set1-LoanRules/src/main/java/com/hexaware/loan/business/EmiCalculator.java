package com.hexaware.loan.business;

/** Standard reducing-balance EMI: P*r*(1+r)^n / ((1+r)^n - 1). */
public final class EmiCalculator {
    private EmiCalculator() { }

    public static double emi(long principal, double annualRatePercent, int months) {
        if (principal <= 0) throw new IllegalArgumentException("Principal must be positive");
        if (months <= 0) throw new IllegalArgumentException("Months must be positive");
        if (annualRatePercent < 0) throw new IllegalArgumentException("Rate cannot be negative");
        if (annualRatePercent == 0) return (double) principal / months;
        double r = annualRatePercent / 12 / 100;
        double factor = Math.pow(1 + r, months);
        return principal * r * factor / (factor - 1);
    }
}
