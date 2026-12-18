package com.hexaware.loan.business;

import static org.junit.jupiter.api.Assertions.*;

import com.hexaware.loan.model.EmploymentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Rules R1, R3, R4, R5, R6")
class EligibilityRulesTest {

    private EligibilityRules rules;

    @BeforeEach
    void setUp() { rules = new EligibilityRules(); }

    // ---------------- R1 Age ----------------
    @ParameterizedTest(name = "age {0} eligible = {1}")
    @DisplayName("R1 age boundaries 21..60")
    @CsvSource({"35,true", "21,true", "20,false", "60,true", "61,false", "0,false"})
    @Tag("smoke")
    void ageRule(int age, boolean expected) {
        assertEquals(expected, rules.isAgeEligible(age));
    }

    // ---------------- R3 Income ----------------
    @ParameterizedTest(name = "income {0} sufficient = {1}")
    @DisplayName("R3 minimum monthly income 25,000")
    @CsvSource({"24999,false", "25000,true", "25001,true", "0,false", "150000,true"})
    @Tag("regression")
    void incomeRule(long income, boolean expected) {
        assertEquals(expected, rules.isIncomeSufficient(income));
    }

    // ---------------- R4 FOIR ----------------
    @ParameterizedTest(name = "income {0}, existing {1}, new {2} -> within = {3}")
    @DisplayName("R4 total EMI must be at most 50% of income")
    @CsvSource({
        "80000, 5000, 10000, true",
        "40000, 10000, 10000, true",     // exactly 50 %
        "40000, 10000, 10001, false",    // one rupee over
        "40000, 0, 20000, true",
        "0, 0, 100, false",              // zero income, no divide-by-zero
        "-10, 0, 0, false"
    })
    @Tag("regression")
    void foirRule(long income, long existing, double newEmi, boolean expected) {
        assertEquals(expected, rules.isWithinFoir(income, existing, newEmi));
    }

    // ---------------- R5 Loan amount ----------------
    @ParameterizedTest(name = "amount {0}, income {1} -> allowed = {2}")
    @DisplayName("R5 amount 50,000..min(20x income, 50 lakh)")
    @CsvSource({
        "49999, 100000, false",
        "50000, 100000, true",
        "2000000, 100000, true",        // exactly 20 x income
        "2000001, 100000, false",
        "5000000, 300000, true",        // absolute cap reached
        "5000001, 300000, false",
        "500000, 0, false"              // zero income
    })
    @Tag("regression")
    void loanAmountRule(long amount, long income, boolean expected) {
        assertEquals(expected, rules.isLoanAmountAllowed(amount, income));
    }

    // ---------------- R6 Employment ----------------
    @ParameterizedTest(name = "{0} with {1} yrs -> eligible = {2}")
    @DisplayName("R6 employment type and experience")
    @CsvSource({
        "SALARIED, 0, false", "SALARIED, 1, true", "SALARIED, 10, true",
        "SELF_EMPLOYED, 2, false", "SELF_EMPLOYED, 3, true",
        "UNEMPLOYED, 0, false", "UNEMPLOYED, 30, false"
    })
    @Tag("regression")
    void employmentRule(EmploymentType type, int years, boolean expected) {
        assertEquals(expected, rules.isEmploymentEligible(type, years));
    }

    @Test
    @DisplayName("Rule limits are the documented constants")
    @Tag("smoke")
    void constants() {
        assertAll("limits",
            () -> assertEquals(21, EligibilityRules.MIN_AGE),
            () -> assertEquals(60, EligibilityRules.MAX_AGE),
            () -> assertEquals(25_000, EligibilityRules.MIN_MONTHLY_INCOME),
            () -> assertEquals(0.50, EligibilityRules.MAX_FOIR),
            () -> assertEquals(50_000, EligibilityRules.MIN_LOAN),
            () -> assertEquals(5_000_000, EligibilityRules.MAX_LOAN));
    }
}
