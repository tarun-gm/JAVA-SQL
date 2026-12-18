package com.hexaware.loan.business;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("R2 - Credit score bands")
class CreditScoreRuleTest {

    @ParameterizedTest(name = "score {0} -> {1}")
    @DisplayName("Band boundaries map to the right band")
    @CsvSource({
        "300,POOR", "549,POOR",
        "550,FAIR", "649,FAIR",
        "650,GOOD", "749,GOOD",
        "750,EXCELLENT", "900,EXCELLENT"
    })
    @Tag("regression")
    void bandBoundaries(int score, CreditBand expected) {
        assertEquals(expected, CreditBand.fromScore(score));
    }

    @ParameterizedTest(name = "score {0} is POOR")
    @DisplayName("Low scores are always POOR")
    @ValueSource(ints = {300, 350, 450, 549})
    @Tag("regression")
    void poorScores(int score) {
        assertEquals(CreditBand.POOR, CreditBand.fromScore(score));
    }

    @ParameterizedTest(name = "score {0} is EXCELLENT")
    @DisplayName("High scores are always EXCELLENT")
    @ValueSource(ints = {750, 800, 850, 900})
    @Tag("regression")
    void excellentScores(int score) {
        assertEquals(CreditBand.EXCELLENT, CreditBand.fromScore(score));
    }

    @ParameterizedTest(name = "score {0} is rejected as invalid")
    @DisplayName("Scores outside 300-900 throw IllegalArgumentException")
    @ValueSource(ints = {299, 0, -5, 901, 1000})
    @Tag("regression")
    void invalidScores(int score) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CreditBand.fromScore(score));
        assertTrue(ex.getMessage().contains("300 and 900"));
    }

    @Test
    @DisplayName("Each band carries its interest rate")
    @Tag("smoke")
    void ratesPerBand() {
        assertAll("rates",
            () -> assertEquals(16.0, CreditBand.POOR.annualRatePercent()),
            () -> assertEquals(13.5, CreditBand.FAIR.annualRatePercent()),
            () -> assertEquals(10.0, CreditBand.GOOD.annualRatePercent()),
            () -> assertEquals(8.5,  CreditBand.EXCELLENT.annualRatePercent()));
    }
}
