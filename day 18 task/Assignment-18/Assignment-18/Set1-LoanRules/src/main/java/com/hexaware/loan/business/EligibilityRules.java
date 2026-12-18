package com.hexaware.loan.business;

import com.hexaware.loan.model.EmploymentType;

/** Rules R1, R3, R4, R5 and R6 as small, pure, individually testable methods. */
public class EligibilityRules {

    public static final int MIN_AGE = 21;
    public static final int MAX_AGE = 60;
    public static final long MIN_MONTHLY_INCOME = 25_000;
    public static final double MAX_FOIR = 0.50;
    public static final long MIN_LOAN = 50_000;
    public static final long MAX_LOAN = 5_000_000;
    public static final int INCOME_MULTIPLE = 20;

    /** R1 */
    public boolean isAgeEligible(int age) {
        return age >= MIN_AGE && age <= MAX_AGE;
    }

    /** R3 */
    public boolean isIncomeSufficient(long monthlyIncome) {
        return monthlyIncome >= MIN_MONTHLY_INCOME;
    }

    /** R4 - (existing + new EMI) must not exceed 50 % of income. */
    public boolean isWithinFoir(long monthlyIncome, long existingEmi, double newEmi) {
        if (monthlyIncome <= 0) return false;
        return (existingEmi + newEmi) <= monthlyIncome * MAX_FOIR;
    }

    /** R5 */
    public boolean isLoanAmountAllowed(long amount, long monthlyIncome) {
        long ceiling = Math.min(monthlyIncome * INCOME_MULTIPLE, MAX_LOAN);
        return amount >= MIN_LOAN && amount <= ceiling;
    }

    /** R6 */
    public boolean isEmploymentEligible(EmploymentType type, int years) {
        return switch (type) {
            case SALARIED      -> years >= 1;
            case SELF_EMPLOYED -> years >= 3;
            case UNEMPLOYED    -> false;
        };
    }
}
