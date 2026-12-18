package com.hexaware.loan.business;

/** Rule R2 - credit score bands and the interest rate offered for each. */
public enum CreditBand {
    POOR(16.0), FAIR(13.5), GOOD(10.0), EXCELLENT(8.5);

    public static final int MIN_SCORE = 300;
    public static final int MAX_SCORE = 900;

    private final double annualRatePercent;

    CreditBand(double annualRatePercent) { this.annualRatePercent = annualRatePercent; }

    public double annualRatePercent() { return annualRatePercent; }

    public static CreditBand fromScore(int score) {
        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException("Credit score must be between 300 and 900: " + score);
        }
        if (score < 550) return POOR;
        if (score < 650) return FAIR;
        if (score < 750) return GOOD;
        return EXCELLENT;
    }
}
