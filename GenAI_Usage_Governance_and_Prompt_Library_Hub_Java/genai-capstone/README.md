# GenAI Usage Governance and Prompt Library Hub

A Java 21, MySQL and JDBC console application for governing enterprise GenAI usage. It manages departments, users, approved models, prompt templates, tags, budgets, usage events and policy violations.

## Technology
- Java 21 (LTS)
- MySQL 8.0+
- JDBC with MySQL Connector/J
- Maven
- JUnit 5

## Project layers
- `entity`: data-only domain classes with private fields, constructors, getters and setters.
- `dao`: service interface and JDBC implementation containing data access and business rules.
- `exception`: project-specific checked exceptions.
- `util`: database connection and external configuration.
- `main`: loop-driven console menu.
- `src/test`: automated unit tests.
- `sql`: organized SQL scripts grouped into database creation, tables, views, sample data, reports and demo/verification.

## Setup and execution
1. Install JDK 21, MySQL Server 8+, and Maven. Confirm `java -version`, `mvn -version` and that MySQL is running.
2. Open MySQL Workbench and follow `sql/README_SQL.md`. Execute the numbered files in order: database, table definitions, views, then sample data.
3. Run the three individual report scripts in `sql/05_reports/` to demonstrate R1, R2 and R3. Run `sql/06_demo/01_verify_database.sql` to verify the inserted records.
4. Open `src/main/resources/db.properties`. Set `db.username` and `db.password` to your local MySQL credentials. Do not commit real credentials to a public repository.
5. Open the project folder in VS Code or IntelliJ and allow Maven to download dependencies.
6. From the project root run `mvn clean test` to compile and execute the tests.
7. Run `mvn exec:java` to start the console menu.

## Demo sequence
- Use menu 12 to list prompt templates. Prompt 4 is InReview; prompt 1 is Approved.
- Use menu 9 with model 3 to demonstrate that an unapproved model is blocked.
- Use menu 9 with prompt 4 to demonstrate that a non-approved prompt is blocked.
- Use menu 9 with approved model 1 or 2 and approved prompt 1 or 2 to record usage. Use a user and department that match (for example user 1, department 1).
- Use menu 8 to configure the current month's budget. Set a low budget for a controlled 80% warning and 100% blocking demonstration.
- Use menu 10 and 11 to create and resolve a violation. A non-empty resolution note is mandatory.
- Use menus 14, 15 and 16 to show reports R1, R2 and R3.

## Functional coverage
- FR1: department, user and AI model registration.
- FR2: prompt creation, lifecycle status updates, tags and prompt-tag junction.
- FR3: token-based cost calculation and usage logging.
- FR4: monthly budgets, 80% warning and blocking when the projected cost exceeds budget.
- FR5: violation creation, listing and resolution with a required note.
- R1-R3: department monthly cost, most-used prompts and violations by type.

## Business rules and assumptions
- Only approved models and prompts can be used for a usage event.
- A user must belong to the department supplied for the usage event.
- The monthly budget is evaluated using the current calendar month.
- A request that would make monthly usage exceed the budget is rejected; reaching 80% or more prints a warning.
- Prompt status values are `Draft`, `InReview`, `Approved` and `Retired`.
- Token cost is `(input tokens + output tokens) * price per 1,000 tokens / 1,000`, using `BigDecimal`.
- Violation records are resolved only when a non-empty resolution note is supplied.
- This is a governance simulation: it records model usage metadata and does not call an external GenAI provider.

## AI assistance disclosure
AI assistance was used during development for scaffolding and review. The project owner should review, test and be able to explain every class, SQL statement and business rule before submission.

## Important notes
- Sample data is for demonstration only.
- The sample usage timestamps are set to `NOW()` so current-month reporting works.
- Run schema script before sample data. If you need a clean reset, drop the `genai_governance_hub` database in MySQL Workbench and rerun the scripts in order.
