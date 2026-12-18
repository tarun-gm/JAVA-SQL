package com.hexaware.loan.business;

import com.hexaware.loan.exception.InvalidApplicantException;
import com.hexaware.loan.model.*;
import java.util.ArrayList;
import java.util.List;

/** Combines the six rules into one decision. */
public class LoanEligibilityService {

    private final EligibilityRules rules;

    public LoanEligibilityService() { this(new EligibilityRules()); }

    public LoanEligibilityService(EligibilityRules rules) { this.rules = rules; }

    public LoanDecision evaluate(Applicant a) {
        validate(a);

        CreditBand band = CreditBand.fromScore(a.creditScore());
        double rate = band.annualRatePercent();
        double emi = EmiCalculator.emi(a.requestedAmount(), rate, a.tenureMonths());

        List<String> reasons = new ArrayList<>();
        if (!rules.isAgeEligible(a.age()))                                   reasons.add("AGE_OUT_OF_RANGE");
        if (band == CreditBand.POOR)                                         reasons.add("CREDIT_SCORE_TOO_LOW");
        if (!rules.isIncomeSufficient(a.monthlyIncome()))                    reasons.add("INCOME_TOO_LOW");
        if (!rules.isEmploymentEligible(a.employmentType(), a.yearsOfExperience()))
                                                                             reasons.add("EMPLOYMENT_NOT_ELIGIBLE");
        if (!rules.isLoanAmountAllowed(a.requestedAmount(), a.monthlyIncome()))
                                                                             reasons.add("LOAN_AMOUNT_NOT_ALLOWED");
        if (!rules.isWithinFoir(a.monthlyIncome(), a.existingMonthlyEmi(), emi))
                                                                             reasons.add("EMI_BURDEN_TOO_HIGH");

        Decision decision;
        if (!reasons.isEmpty())            decision = Decision.REJECTED;
        else if (band == CreditBand.FAIR)  decision = Decision.REFERRED;
        else                               decision = Decision.APPROVED;

        return new LoanDecision(decision, List.copyOf(reasons), rate, emi);
    }

    /** Input validation: bad DATA, as opposed to an ineligible applicant. */
    void validate(Applicant a) {
        if (a == null) throw new InvalidApplicantException("Applicant is required");
        if (a.age() < 0 || a.age() > 100) throw new InvalidApplicantException("Age is not realistic: " + a.age());
        if (a.creditScore() < CreditBand.MIN_SCORE || a.creditScore() > CreditBand.MAX_SCORE)
            throw new InvalidApplicantException("Credit score must be 300-900: " + a.creditScore());
        if (a.monthlyIncome() < 0) throw new InvalidApplicantException("Income cannot be negative");
        if (a.existingMonthlyEmi() < 0) throw new InvalidApplicantException("Existing EMI cannot be negative");
        if (a.employmentType() == null) throw new InvalidApplicantException("Employment type is required");
        if (a.yearsOfExperience() < 0) throw new InvalidApplicantException("Experience cannot be negative");
        if (a.requestedAmount() <= 0) throw new InvalidApplicantException("Requested amount must be positive");
        if (a.tenureMonths() < 6 || a.tenureMonths() > 360)
            throw new InvalidApplicantException("Tenure must be 6-360 months: " + a.tenureMonths());
    }
}
