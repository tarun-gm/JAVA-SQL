# Task 5 – Tags and the disabled test

* `@Tag("smoke")` – a small, fast set that must pass on every commit (clean approval, FAIR → REFERRED, null
  applicant, rate table, constants, age rule, EMI known value).
* `@Tag("regression")` – the full protective set (all boundaries, every rejection reason, invalid-input cases).
* Run only one group:
  * Maven: `mvn test -Dgroups=smoke` or `mvn test -Dgroups=regression`
  * Console launcher: `--include-tag smoke`
* Evidence: `docs/tag-run-output.txt`.

**Disabled test:** `LoanEligibilityServiceTest.coApplicantIncome`
`@Disabled("Co-applicant income is out of scope until the business confirms the rule (ticket LOAN-142)")`
The test describes behaviour we want later (combined income passing R3). It is skipped, not deleted, so the
intent is documented and shows as "1 skipped" in every run instead of being silently forgotten.
