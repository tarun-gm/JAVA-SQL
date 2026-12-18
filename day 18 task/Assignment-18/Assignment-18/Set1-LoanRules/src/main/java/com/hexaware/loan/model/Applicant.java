package com.hexaware.loan.model;

/** Loan applicant. Money values are whole rupees. */
public record Applicant(String name, int age, int creditScore, long monthlyIncome,
                        long existingMonthlyEmi, EmploymentType employmentType,
                        int yearsOfExperience, long requestedAmount, int tenureMonths) { }
