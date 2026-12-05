package com.bank.loan.task4;

import java.util.List;

public class Task4_BatchProcessing {

    enum Employment { SALARIED, SELF_EMPLOYED, BUSINESS, UNEMPLOYED }

    enum Status { APPROVED, MANUAL_REVIEW, REJECTED }

    record Applicant(int id, String name, int age, double monthlyIncome, int creditScore,
                     Employment employment, int activeLoans, double existingEmi, double requestedEmi) {
    }

    record Decision(Status status, String reason) {
    }

    record Offer(double rate, String product) {
    }

    static final int DAILY_APPROVAL_LIMIT = 3;

    static Offer offerFor(Integer score) {
        return switch (score) {
            case Integer s when s >= 800 -> new Offer(8.50, "Platinum Personal Loan");
            case Integer s when s >= 750 -> new Offer(9.50, "Gold Personal Loan");
            case Integer s when s >= 700 -> new Offer(11.00, "Standard Personal Loan");
            case Integer s when s >= 650 -> new Offer(13.50, "Basic Personal Loan");
            default -> new Offer(0.0, "-");
        };
    }

    static double obligationRatio(Applicant a) {
        return (a.existingEmi() + a.requestedEmi()) / a.monthlyIncome();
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

    static Decision evaluate(Applicant a) {
        String failure;

        if (a.age() < 21 || a.age() > 60) {
            failure = "Age outside 21-60";
        } else if (obligationRatio(a) > 0.50) {
            failure = "EMI obligations above 50% of income";
        } else if (a.creditScore() < 650) {
            failure = "Credit score below 650";
        } else if (!employmentAcceptable(a)) {
            failure = "Employment type not eligible";
        } else if (a.activeLoans() > 3) {
            failure = "More than 3 active loans";
        } else {
            failure = null;
        }

        if (failure != null) {
            return new Decision(Status.REJECTED, failure);
        }
        if (obligationRatio(a) > 0.40) {
            return new Decision(Status.MANUAL_REVIEW, "Obligations between 40% and 50%");
        }
        return new Decision(Status.APPROVED, "All checks passed");
    }

    static boolean isInvalid(Applicant a) {
        return a.age() < 0 || a.monthlyIncome() <= 0 || a.creditScore() < 300 || a.creditScore() > 900;
    }

    public static void main(String[] args) {
        var applicants = List.of(
                new Applicant(1, "Arjun Mehta", 32, 85000, 780, Employment.SALARIED, 1, 10000, 20000),
                new Applicant(2, "Priya Nair", 28, 60000, 720, Employment.SALARIED, 0, 5000, 22000),
                new Applicant(3, "Rohit Verma", 19, 40000, 700, Employment.SALARIED, 0, 0, 8000),
                new Applicant(4, "Sneha Kulkarni", 35, 0, 760, Employment.SALARIED, 1, 5000, 10000),
                new Applicant(5, "Imran Shaikh", 45, 120000, 820, Employment.BUSINESS, 2, 10000, 30000),
                new Applicant(6, "Kavita Rao", -5, 55000, 690, Employment.SALARIED, 0, 0, 12000),
                new Applicant(7, "Deepak Joshi", 41, 50000, 640, Employment.SALARIED, 1, 4000, 9000),
                new Applicant(8, "Neha Iyer", 38, 95000, 910, Employment.SALARIED, 0, 0, 25000),
                new Applicant(9, "Vikram Singh", 52, 70000, 705, Employment.SELF_EMPLOYED, 1, 8000, 18000),
                new Applicant(10, "Anita Dsouza", 30, 65000, 760, Employment.SALARIED, 0, 0, 15000)
        );

        int approved = 0;
        int processed = 0;

        for (var a : applicants) {
            processed++;

            if (isInvalid(a)) {
                System.out.println(a.id() + "  " + a.name() + "  INVALID record, skipped");
                continue;
            }

            var d = evaluate(a);
            System.out.println(a.id() + "  " + a.name() + "  " + d.status() + "  " + d.reason());

            if (d.status() == Status.APPROVED) {
                approved++;
                if (approved == DAILY_APPROVAL_LIMIT) {
                    System.out.println("Daily approval limit reached");
                    break;
                }
            }
        }

        System.out.println("Processed " + processed + " of " + applicants.size() + ", approved " + approved);
    }
}
