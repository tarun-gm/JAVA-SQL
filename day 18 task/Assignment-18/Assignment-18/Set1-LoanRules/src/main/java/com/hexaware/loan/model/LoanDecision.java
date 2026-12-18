package com.hexaware.loan.model;

import java.util.List;

/** Outcome of an eligibility check. reasons is empty unless REJECTED. */
public record LoanDecision(Decision decision, List<String> reasons,
                           double annualRatePercent, double monthlyEmi) { }
