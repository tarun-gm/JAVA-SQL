package com.hexaware.loan.business;

import static com.hexaware.loan.business.ApplicantBuilder.anApplicant;
import static org.junit.jupiter.api.Assertions.*;

import com.hexaware.loan.exception.InvalidApplicantException;
import com.hexaware.loan.model.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Loan eligibility - end to end through all six rules")
class LoanEligibilityServiceTest {

    private LoanEligibilityService service;
    private Applicant clean;

    @BeforeEach
    void prepareApplicants() {
        service = new LoanEligibilityService();
        clean = anApplicant().build();             // score 780, income 80k, 5 yr salaried, 5 lakh / 60 m
    }

    @AfterEach
    void cleanUp(TestInfo info) {
        clean = null;
        service = null;
        System.out.println("  finished: " + info.getDisplayName());
    }

    @Test
    @DisplayName("TC30 clean applicant is APPROVED at 8.5%")
    @Tag("smoke")
    void approvedApplicant() {
        LoanDecision d = service.evaluate(clean);
        assertAll("approved decision",
            () -> assertEquals(Decision.APPROVED, d.decision()),
            () -> assertTrue(d.reasons().isEmpty()),
            () -> assertEquals(8.5, d.annualRatePercent()),
            () -> assertEquals(10_258.0, d.monthlyEmi(), 1.0));
    }

    @Test
    @DisplayName("TC15 FAIR credit band is REFERRED to manual underwriting")
    @Tag("smoke")
    void fairIsReferred() {
        LoanDecision d = service.evaluate(anApplicant().creditScore(600).build());
        assertAll(
            () -> assertEquals(Decision.REFERRED, d.decision()),
            () -> assertEquals(13.5, d.annualRatePercent()),
            () -> assertTrue(d.reasons().isEmpty()));
    }

    @Test
    @DisplayName("GOOD credit band is APPROVED at 10%")
    @Tag("regression")
    void goodIsApproved() {
        LoanDecision d = service.evaluate(anApplicant().creditScore(700).build());
        assertEquals(Decision.APPROVED, d.decision());
        assertEquals(10.0, d.annualRatePercent());
    }

    @Test
    @DisplayName("TC14 POOR credit score is REJECTED")
    @Tag("regression")
    void poorIsRejected() {
        LoanDecision d = service.evaluate(anApplicant().creditScore(500).build());
        assertEquals(Decision.REJECTED, d.decision());
        assertEquals(java.util.List.of("CREDIT_SCORE_TOO_LOW"), d.reasons());
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @DisplayName("Each single rule failure is REJECTED with its own reason")
    @CsvSource({
        "age 20,                   20, 80000, 'SALARIED',      5, 500000, AGE_OUT_OF_RANGE",
        "age 61,                   61, 80000, 'SALARIED',      5, 500000, AGE_OUT_OF_RANGE",
        "income 24999,             30, 24999, 'SALARIED',      5, 100000, INCOME_TOO_LOW",
        "salaried 0 yrs,           30, 80000, 'SALARIED',      0, 500000, EMPLOYMENT_NOT_ELIGIBLE",
        "self employed 2 yrs,      30, 80000, 'SELF_EMPLOYED', 2, 500000, EMPLOYMENT_NOT_ELIGIBLE",
        "unemployed,               30, 80000, 'UNEMPLOYED',    9, 500000, EMPLOYMENT_NOT_ELIGIBLE",
        "amount below minimum,     30, 80000, 'SALARIED',      5, 49999,  LOAN_AMOUNT_NOT_ALLOWED",
        "amount above 20x income,  30, 80000, 'SALARIED',      5, 1600001,LOAN_AMOUNT_NOT_ALLOWED"
    })
    @Tag("regression")
    void singleRuleFailures(String label, int age, long income, EmploymentType type, int years,
                            long amount, String expectedReason) {
        Applicant a = anApplicant().age(age).income(income).employment(type, years).amount(amount).build();
        LoanDecision d = service.evaluate(a);
        assertAll(label,
            () -> assertEquals(Decision.REJECTED, d.decision()),
            () -> assertTrue(d.reasons().contains(expectedReason), "reasons were " + d.reasons()));
    }

    @Test
    @DisplayName("TC23 EMI burden too high is REJECTED")
    @Tag("regression")
    void emiBurdenTooHigh() {
        // 6 lakh over 12 months at 8.5% -> EMI ~52k on income 30k
        Applicant a = anApplicant().income(30_000).amount(600_000).tenure(12).build();
        LoanDecision d = service.evaluate(a);
        assertAll(
            () -> assertEquals(Decision.REJECTED, d.decision()),
            () -> assertTrue(d.reasons().contains("EMI_BURDEN_TOO_HIGH")));
    }

    @Test
    @DisplayName("Existing EMIs count towards the debt-burden rule")
    @Tag("regression")
    void existingEmiCounts() {
        Applicant a = anApplicant().existingEmi(35_000).build();     // 35k + ~10.3k > 40k
        assertTrue(service.evaluate(a).reasons().contains("EMI_BURDEN_TOO_HIGH"));
    }

    @Test
    @DisplayName("TC31 several failures are all reported")
    @Tag("regression")
    void multipleFailures() {
        Applicant a = anApplicant().age(19).creditScore(400).income(10_000)
                .employment(EmploymentType.UNEMPLOYED, 0).amount(20_000).build();
        LoanDecision d = service.evaluate(a);
        assertAll("all reasons",
            () -> assertEquals(Decision.REJECTED, d.decision()),
            () -> assertTrue(d.reasons().containsAll(java.util.List.of(
                    "AGE_OUT_OF_RANGE", "CREDIT_SCORE_TOO_LOW", "INCOME_TOO_LOW",
                    "EMPLOYMENT_NOT_ELIGIBLE", "LOAN_AMOUNT_NOT_ALLOWED"))));
    }

    @Test
    @DisplayName("TC32 null applicant throws InvalidApplicantException")
    @Tag("smoke")
    void nullApplicant() {
        assertThrows(InvalidApplicantException.class, () -> service.evaluate(null));
    }

    @Test
    @DisplayName("TC06/TC32 invalid data throws InvalidApplicantException with a clear message")
    @Tag("regression")
    void invalidData() {
        assertAll("invalid applicants",
            () -> assertThrows(InvalidApplicantException.class, () -> service.evaluate(anApplicant().age(-1).build())),
            () -> assertThrows(InvalidApplicantException.class, () -> service.evaluate(anApplicant().age(101).build())),
            () -> assertThrows(InvalidApplicantException.class, () -> service.evaluate(anApplicant().creditScore(299).build())),
            () -> assertThrows(InvalidApplicantException.class, () -> service.evaluate(anApplicant().creditScore(901).build())),
            () -> assertThrows(InvalidApplicantException.class, () -> service.evaluate(anApplicant().income(-1).build())),
            () -> assertThrows(InvalidApplicantException.class, () -> service.evaluate(anApplicant().existingEmi(-1).build())),
            () -> assertThrows(InvalidApplicantException.class, () -> service.evaluate(anApplicant().amount(0).build())),
            () -> assertThrows(InvalidApplicantException.class, () -> service.evaluate(anApplicant().tenure(5).build())),
            () -> assertThrows(InvalidApplicantException.class, () -> service.evaluate(anApplicant().tenure(361).build())),
            () -> assertThrows(InvalidApplicantException.class, () -> service.evaluate(anApplicant().employment(null, 1).build())),
            () -> assertThrows(InvalidApplicantException.class, () -> service.evaluate(anApplicant().employment(EmploymentType.SALARIED, -1).build())));
        InvalidApplicantException ex = assertThrows(InvalidApplicantException.class,
            () -> service.evaluate(anApplicant().tenure(3).build()));
        assertTrue(ex.getMessage().contains("6-360"));
    }

    @Test
    @DisplayName("Service can be built with a custom rules object")
    @Tag("regression")
    void customRules() {
        EligibilityRules alwaysYes = new EligibilityRules() {
            @Override public boolean isAgeEligible(int age) { return true; }
        };
        LoanDecision d = new LoanEligibilityService(alwaysYes).evaluate(anApplicant().age(19).build());
        assertEquals(Decision.APPROVED, d.decision());
    }

    @Test
    @Disabled("Co-applicant income is out of scope until the business confirms the rule (ticket LOAN-142)")
    @DisplayName("Combined income of two applicants should lift an income-based rejection")
    @Tag("regression")
    void coApplicantIncome() {
        // Intended future behaviour: 20,000 + 20,000 combined income would pass R3.
        LoanDecision d = service.evaluate(anApplicant().income(20_000).amount(100_000).build());
        assertEquals(Decision.APPROVED, d.decision());
    }
}
