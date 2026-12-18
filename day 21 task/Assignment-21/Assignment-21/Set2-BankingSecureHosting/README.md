# Assignment-21 · Set 2 – Banking Application: Secure Cloud Hosting

Customer-statement service · Java 21 · MySQL 8.4 LTS · Docker · AWS (Azure equivalents included)

## Structure
```
Set2-BankingSecureHosting/
├── Dockerfile                      multi-stage build, non-root user (Task 4)
├── .dockerignore
├── pom.xml
├── src/main/java/com/hexaware/statement/
│   ├── StatementServiceApplication.java   /health and /ready endpoints
│   └── SecretResolver.java                reads NAME_FILE or NAME at run time (Task 5)
├── deploy/ecs-task-definition.json        secrets injected from AWS Secrets Manager
├── scripts/
│   ├── build-and-measure.sh               builds the image, records size -> docs/container-build-output.txt
│   └── run-with-secret-file.sh            runs the container with a read-only mounted secret
└── docs/
    ├── architecture.svg / .png            Task 1 - architecture sketch
    ├── 01-architecture.md                 Task 1 - design explanation + Azure mapping
    ├── 02-managed-db-comparison.md        Task 2 - RDS vs Azure MySQL (2 advantages + 2 limitations each)
    ├── 03-shared-responsibility.md        Task 3
    ├── 04-container-build.md              Task 4 - Dockerfile explanation, size
    ├── 05-secrets.md                      Task 5
    └── local-run-evidence.txt             real run of the service with a mounted-file secret
```

## Deliverables checklist
| Deliverable | File |
|---|---|
| Architecture sketch | `docs/architecture.png` (+ `.svg`, `01-architecture.md`) |
| Comparison note | `docs/02-managed-db-comparison.md` |
| Dockerfile | `Dockerfile` |
| Container build output | run `./scripts/build-and-measure.sh` → `docs/container-build-output.txt` |

## Important – build output and image size
The environment used to prepare this assignment had **no Docker and no container-registry access**, so the image
was **not built there** and `container-build-output.txt` is not included. The Dockerfile is complete; run:
```bash
./scripts/build-and-measure.sh        # needs Docker; writes the log + exact image size
```
`docs/04-container-build.md` contains an *estimated* size (~160–195 MB) clearly marked as an estimate – replace
it with the measured figure. What **was** run for real: the Java service itself against a MySQL server,
including the secret-from-file mechanism (`docs/local-run-evidence.txt`).

## Quick start
```bash
docker build -t statement-service:1.0.0 .
export DB_URL='jdbc:mysql://<host>:3306/statements' DB_USER=stmt_app DB_PASSWORD='<password>'
./scripts/run-with-secret-file.sh
curl localhost:8080/health ; curl localhost:8080/ready
```
