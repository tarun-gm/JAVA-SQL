package com.hexaware.loan.business;

import com.hexaware.loan.model.Applicant;
import com.hexaware.loan.model.EmploymentType;

/** Test helper: starts from a clean, approvable applicant; each test changes only what it cares about. */
final class ApplicantBuilder {
    private String name = "Asha";
    private int age = 30;
    private int creditScore = 780;
    private long monthlyIncome = 80_000;
    private long existingEmi = 5_000;
    private EmploymentType employment = EmploymentType.SALARIED;
    private int years = 5;
    private long amount = 500_000;
    private int tenure = 60;

    static ApplicantBuilder anApplicant() { return new ApplicantBuilder(); }

    ApplicantBuilder age(int v)            { age = v; return this; }
    ApplicantBuilder creditScore(int v)    { creditScore = v; return this; }
    ApplicantBuilder income(long v)        { monthlyIncome = v; return this; }
    ApplicantBuilder existingEmi(long v)   { existingEmi = v; return this; }
    ApplicantBuilder employment(EmploymentType v, int y) { employment = v; years = y; return this; }
    ApplicantBuilder amount(long v)        { amount = v; return this; }
    ApplicantBuilder tenure(int v)         { tenure = v; return this; }

    Applicant build() {
        return new Applicant(name, age, creditScore, monthlyIncome, existingEmi, employment, years, amount, tenure);
    }
}
