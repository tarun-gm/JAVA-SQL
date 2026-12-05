package com.bank.loan.task2;

import java.util.List;

public class Task2_EligibilityRules {

    enum Employment { SALARIED, SELF_EMPLOYED, BUSINESS, UNEMPLOYED }

    enum Status { APPROVED, MANUAL_REVIEW, REJECTED }

    record Applicant(int id, String name, int age, double monthlyIncome, int creditScore,
                     Employment employment, int activeLoans, double existingEmi, double requestedEmi) {
    }

    record Decision(Status status, String reason) {
    }

    static final int MIN_AGE = 21;
    static final int MAX_AGE = 60;
    static final double MAX_OBLIGATION_RATIO = 0.50;
    static final double REVIEW_RATIO = 0.40;
    static final int MIN_SCORE = 650;
    static final int MAX_ACTIVE_LOANS = 3;

    static boolean ageInBand(Applicant a) {
        return a.age() >= MIN_AGE && a.age() <= MAX_AGE;
    }

    static double obligationRatio(Applicant a) {
        return (a.existingEmi() + a.requestedEmi()) / a.monthlyIncome();
    }

    static boolean ratioWithinLimit(Applicant a) {
        return obligationRatio(a) <= MAX_OBLIGATION_RATIO;
    }

    static boolean scoreAcceptable(Applicant a) {
        return a.creditScore() >= MIN_SCORE;
    }

    static boolean employmentAcceptable(Applicant a) {
        if (a.employment() == Employment.UNEMPLOYED) {
            return false;
        } else if (a.employment() == Employment.SELF_EMPLOYED) {
            if (a.creditScore() < 700) {
                return false;
            }
            return a.monthlyIncome() >= 30000;
        }
        return true;
    }

    static boolean loanCountWithinLimit(Applicant a) {
        return a.activeLoans() <= MAX_ACTIVE_LOANS;
    }

    static Decision evaluate(Applicant a) {
        String failure;

        if (!ageInBand(a)) {
            failure = "Age outside 21-60";
        } else if (!ratioWithinLimit(a)) {
            failure = "EMI obligations above 50% of income";
        } else if (!scoreAcceptable(a)) {
            failure = "Credit score below 650";
        } else if (!employmentAcceptable(a)) {
            failure = "Employment type not eligible";
        } else if (!loanCountWithinLimit(a)) {
            failure = "More than 3 active loans";
        } else {
            failure = null;
        }

        if (failure != null) {
            return new Decision(Status.REJECTED, failure);
        }
        if (obligationRatio(a) > REVIEW_RATIO) {
            return new Decision(Status.MANUAL_REVIEW, "Obligations between 40% and 50%");
        }
        return new Decision(Status.APPROVED, "All checks passed");
    }

    public static void main(String[] args) {
        var applicants = List.of(
                new Applicant(1, "Arjun Mehta", 32, 85000, 780, Employment.SALARIED, 1, 10000, 20000),
                new Applicant(2, "Priya Nair", 28, 60000, 720, Employment.SALARIED, 0, 5000, 22000),
                new Applicant(3, "Rohit Verma", 19, 40000, 700, Employment.SALARIED, 0, 0, 8000),
                new Applicant(5, "Imran Shaikh", 45, 120000, 820, Employment.BUSINESS, 2, 10000, 30000),
                new Applicant(7, "Deepak Joshi", 41, 50000, 640, Employment.SALARIED, 1, 4000, 9000),
                new Applicant(9, "Vikram Singh", 52, 70000, 705, Employment.SELF_EMPLOYED, 1, 8000, 18000),
                new Applicant(10, "Anita Dsouza", 30, 65000, 760, Employment.UNEMPLOYED, 0, 0, 15000)
        );

        for (var a : applicants) {
            var d = evaluate(a);
            System.out.println(a.id() + "  " + a.name() + "  " + d.status() + "  " + d.reason());
        }
    }
}
