package com.bank.loan.task1;

import java.util.List;

public class Task1_ProjectSetup {

    enum Employment { SALARIED, SELF_EMPLOYED, BUSINESS, UNEMPLOYED }

    record Applicant(int id, String name, int age, double monthlyIncome, int creditScore,
                     Employment employment, int activeLoans, double existingEmi, double requestedEmi) {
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

        System.out.println("Loan Eligibility Engine - applicants loaded: " + applicants.size());
        for (var a : applicants) {
            System.out.println(a.id() + "  " + a.name() + "  age " + a.age() + "  income " + a.monthlyIncome());
        }
    }
}
