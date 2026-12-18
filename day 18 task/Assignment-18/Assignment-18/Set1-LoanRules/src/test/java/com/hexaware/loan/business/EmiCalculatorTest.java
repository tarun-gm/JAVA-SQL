package com.hexaware.loan.business;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@DisplayName("EMI calculator")
class EmiCalculatorTest {

    @Test
    @DisplayName("100,000 at 12% for 12 months is about 8,884.88")
    @Tag("smoke")
    void knownValue() {
        assertEquals(8884.88, EmiCalculator.emi(100_000, 12.0, 12), 0.01);
    }

    @Test
    @DisplayName("0% interest is simply principal divided by months")
    @Tag("regression")
    void zeroInterest() {
        assertEquals(10_000.0, EmiCalculator.emi(120_000, 0, 12), 0.0001);
    }

    @Test
    @DisplayName("Invalid arguments throw IllegalArgumentException")
    @Tag("regression")
    void invalidArguments() {
        assertAll("invalid",
            () -> assertThrows(IllegalArgumentException.class, () -> EmiCalculator.emi(0, 10, 12)),
            () -> assertThrows(IllegalArgumentException.class, () -> EmiCalculator.emi(-5, 10, 12)),
            () -> assertThrows(IllegalArgumentException.class, () -> EmiCalculator.emi(1000, 10, 0)),
            () -> assertThrows(IllegalArgumentException.class, () -> EmiCalculator.emi(1000, -1, 12)));
    }
}
