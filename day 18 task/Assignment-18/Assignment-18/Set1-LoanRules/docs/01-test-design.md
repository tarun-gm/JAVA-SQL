# Task 1 – Test Design (written BEFORE any test code)

## The six loan-eligibility rules under test
| # | Rule | Definition used |
|---|------|-----------------|
| R1 | Age | Applicant age must be 21 – 60 (inclusive) |
| R2 | Credit score band | Valid score 300–900. POOR 300–549 (reject), FAIR 550–649 (refer), GOOD 650–749, EXCELLENT 750–900. Rates: 16.0 / 13.5 / 10.0 / 8.5 % |
| R3 | Minimum income | Monthly income ≥ 25,000 |
| R4 | Debt burden (FOIR) | (existing EMI + new EMI) ≤ 50 % of monthly income |
| R5 | Loan amount | 50,000 ≤ amount ≤ min(20 × monthly income, 5,000,000) |
| R6 | Employment | SALARIED ≥ 1 yr experience; SELF_EMPLOYED ≥ 3 yrs; UNEMPLOYED never eligible |

Final decision: any failed rule → **REJECTED**; all pass and band FAIR → **REFERRED** (manual underwriting); otherwise **APPROVED**.
Invalid input (null applicant, score outside 300–900, tenure outside 6–360 months, negative money, …) → `InvalidApplicantException` (an `IllegalArgumentException`).

## Test-case table
Types: **P** positive · **N** negative · **B** boundary · **E** edge / invalid input

| ID | Rule | Type | Input | Expected |
|----|------|------|-------|----------|
| TC01 | R1 | P | age 35 | eligible |
| TC02 | R1 | B | age 21 (lower limit) | eligible |
| TC03 | R1 | B | age 20 (just below) | not eligible |
| TC04 | R1 | B | age 60 (upper limit) | eligible |
| TC05 | R1 | B | age 61 (just above) | not eligible |
| TC06 | R1 | E | age -1 / 101 in a full application | InvalidApplicantException |
| TC07 | R2 | B | score 300 | POOR |
| TC08 | R2 | B | score 549 / 550 | POOR / FAIR |
| TC09 | R2 | B | score 649 / 650 | FAIR / GOOD |
| TC10 | R2 | B | score 749 / 750 | GOOD / EXCELLENT |
| TC11 | R2 | B | score 900 | EXCELLENT |
| TC12 | R2 | E | score 299, 0, -5, 901, 1000 | IllegalArgumentException |
| TC13 | R2 | P | each band | rate 16.0 / 13.5 / 10.0 / 8.5 |
| TC14 | R2 | N | POOR score in full application | REJECTED, reason CREDIT_SCORE_TOO_LOW |
| TC15 | R2 | P | FAIR score, everything else fine | REFERRED |
| TC16 | R3 | B | income 24,999 | not sufficient |
| TC17 | R3 | B | income 25,000 | sufficient |
| TC18 | R3 | N | income 0 | not sufficient |
| TC19 | R4 | P | income 80,000, total EMI 15,000 | within limit |
| TC20 | R4 | B | income 40,000, total EMI 20,000 (exactly 50 %) | within limit |
| TC21 | R4 | B | income 40,000, total EMI 20,001 | exceeds limit |
| TC22 | R4 | E | income 0 | exceeds limit (no divide-by-zero) |
| TC23 | R4 | N | income 30,000, 6 lakh over 12 months | REJECTED, reason EMI_BURDEN_TOO_HIGH |
| TC24 | R5 | B | amount 49,999 / 50,000 | too small / allowed |
| TC25 | R5 | B | income 100,000: 2,000,000 / 2,000,001 | allowed / too large (20× income) |
| TC26 | R5 | B | income 300,000: 5,000,000 / 5,000,001 | allowed / too large (absolute cap) |
| TC27 | R6 | B | SALARIED 0 yr / 1 yr | not eligible / eligible |
| TC28 | R6 | B | SELF_EMPLOYED 2 yr / 3 yr | not eligible / eligible |
| TC29 | R6 | N | UNEMPLOYED, 30 yrs experience | not eligible |
| TC30 | all | P | clean applicant (score 780, income 80k, 5 yr salaried, 5 lakh / 60 m) | APPROVED, rate 8.5 |
| TC31 | all | N | several failures at once | REJECTED with every reason listed |
| TC32 | all | E | null applicant, tenure 3 / 361, negative income, null employment | InvalidApplicantException |
| TC33 | EMI | P | 100,000 @ 12 % for 12 m | ≈ 8,884.88 |
| TC34 | EMI | E | 0 % interest | principal ÷ months |
| TC35 | EMI | E | principal ≤ 0, months ≤ 0, negative rate | IllegalArgumentException |
