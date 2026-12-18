# Assignment-18 · Set 1 – Loan Rules Test Suite

Java 21 · JUnit 5 · JaCoCo · Maven

## Structure
```
Set1-LoanRules/
├── pom.xml                         JUnit 5, Surefire, JaCoCo (90 % gate on the business package)
├── docs/
│   ├── 01-test-design.md           Task 1 - test-design table (35 cases: positive/negative/boundary/edge)
│   ├── 04-coverage-notes.md        Task 4 - coverage result + what coverage does not prove
│   ├── 05-tags-and-disabled.md     Task 5 - smoke/regression tags, disabled test + reason
│   ├── test-run-output.txt         full run (76 found, 75 passed, 1 skipped)
│   ├── tag-run-output.txt          smoke-only and regression-only runs
│   ├── coverage-summary.txt        JaCoCo numbers
│   └── coverage-report/            JaCoCo HTML (html/index.html) + CSV
├── tools/JacocoReport.java         report generator used when Maven Central was not reachable
├── src/main/java/com/hexaware/loan/
│   ├── model/      Applicant, EmploymentType, Decision, LoanDecision
│   ├── business/   CreditBand, EmiCalculator, EligibilityRules, LoanEligibilityService
│   └── exception/  InvalidApplicantException
└── src/test/java/com/hexaware/loan/business/
    ├── ApplicantBuilder.java
    ├── CreditScoreRuleTest.java        @ParameterizedTest @CsvSource + @ValueSource, assertThrows
    ├── EligibilityRulesTest.java       R1, R3, R4, R5, R6 boundaries
    ├── EmiCalculatorTest.java
    └── LoanEligibilityServiceTest.java @BeforeEach/@AfterEach, assertAll, tags, @Disabled
```

## Run
```bash
mvn test                      # all tests + JaCoCo report in target/site/jacoco/index.html
mvn test -Dgroups=smoke       # only smoke tests
mvn verify                    # also enforces the 90 % rule
```

## Assumption
The Day 11 rule sheet was not supplied, so the six rules (age, credit bands, income, debt burden,
loan amount, employment) are defined in `docs/01-test-design.md`. If your Day 11 limits differ, change the
constants in `EligibilityRules` / `CreditBand` and the matching test values.

## Requirement checklist
| Requirement | Where |
|---|---|
| Test-design table before tests | `docs/01-test-design.md` |
| ≥ 15 tests, `@ParameterizedTest` with `@CsvSource` and `@ValueSource`, `assertThrows` | 76 test executions (26 test methods); `CreditScoreRuleTest`, `EligibilityRulesTest` |
| `@BeforeEach`, `@AfterEach`, `@DisplayName`, `assertAll` | `LoanEligibilityServiceTest` |
| JaCoCo > 90 % on business package | 100 % lines / 100 % branches |
| `@Tag` smoke/regression + one `@Disabled` with reason | all test classes; `coApplicantIncome` |

> The sample output was produced with the JUnit 5.10 / JaCoCo 0.8.11 jars available in the sandbox
> (Maven Central was not reachable); the pom uses current versions of the same libraries.
