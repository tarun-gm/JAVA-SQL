# Task 4 – Coverage (JaCoCo)

Run: JaCoCo 0.8.11 agent attached to the JUnit 5 run (`mvn test` does the same through `jacoco-maven-plugin`).
Full HTML report: `docs/coverage-report/html/index.html` · CSV: `docs/coverage-report/jacoco.csv` · console table: `docs/coverage-summary.txt`

| Package | Lines | Branches |
|---|---|---|
| `com.hexaware.loan.business` (the business package) | 60 / 60 = **100 %** | 79 / 79 = **100 %** |
| `com.hexaware.loan.model` | 4 / 4 | – |
| `com.hexaware.loan.exception` | 1 / 1 | – |

Target "business package above 90 %" is met. The pom enforces it: `mvn verify` fails if line coverage of
`com.hexaware.loan.business` drops below 90 %.

## What coverage does NOT prove
* **Correct assertions.** A line is "covered" if it ran, not if a test checked its result. A test with no
  assertion gives 100 % coverage and zero protection.
* **Correct requirements.** If the rule itself is wrong (e.g. the age limit should be 18), every test can pass and
  coverage can be 100 % while the bank still makes bad decisions.
* **Missing code / missing rules.** Code that was never written (a co-applicant rule, a fraud check) cannot show
  up as uncovered. The disabled `coApplicantIncome` test is exactly such a gap.
* **All input combinations.** Branch coverage shows each `if` went both ways at least once, not that every
  combination of rules was tried together, or that every value near a boundary was tested.
* **Non-functional qualities.** Performance, concurrency, security, usability and integration with a real
  database or UI are invisible to unit-test coverage.
* **Test quality overall.** Mutation testing (e.g. PIT) is a better measure of whether tests really detect bugs.
