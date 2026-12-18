# Task 5 – Supplying secrets without storing them in the image

## The rule
An image is a **permanent, shareable artefact**: every layer is kept, `docker history` shows every command, and
anyone who can pull the image can read anything inside it. So connection strings, passwords and keys must never
appear in the `Dockerfile` (`ENV`, `ARG`, `COPY`), in the source tree, or in an `.env` file copied into the build.
`ARG` values are also stored in image metadata, so they are **not** a safe way to pass secrets either.

Instead the image is **generic** and the secret is **injected when the container starts**.

## How it works in this project
1. Secrets live in a managed store – **AWS Secrets Manager** (Azure: **Key Vault**), encrypted with KMS, with
   audit logging and automatic rotation.
2. The container's **IAM role** (task role / execution role; Azure: managed identity) is allowed to read exactly
   that one secret. No access keys are stored anywhere.
3. At start-up the platform fetches the secret and injects it:
   * **ECS/Fargate:** the `secrets` block in `deploy/ecs-task-definition.json` maps
     `DB_PASSWORD` → the Secrets Manager ARN. The password never appears in the task definition text, only the ARN.
   * **Azure Container Apps:** `secretRef` pointing at a Key Vault reference.
   * **Kubernetes / Docker:** mount the secret as a **file** (e.g. `/run/secrets/db_password`) and set
     `DB_PASSWORD_FILE`; see `scripts/run-with-secret-file.sh`.
4. The application reads it at run time with `SecretResolver` (`NAME_FILE` first, then env var `NAME`) and
   never logs it. The failed-readiness log line contains only the SQLState.
5. **Rotation:** Secrets Manager rotates the DB password on a schedule; the task is restarted (or the app
   re-reads the file) to pick up the new value – no image rebuild.

## Env var vs mounted file
Environment variables are convenient but are visible to anyone who can run `docker inspect` / read
`/proc/<pid>/environ`, and can leak through crash dumps. A **mounted read-only file** (`DB_PASSWORD_FILE`) is
the safer default for Docker/Kubernetes; on ECS the platform injects the value into the process environment, so
protect it with tight IAM, no shell access to tasks and no env-dumping endpoints.

## Other protections
* DB connection uses TLS with certificate verification (`sslMode=VERIFY_IDENTITY`).
* Non-secret settings (host, port, user name) can be plain environment variables.
* `.dockerignore` and `.gitignore` exclude `.env`, `*.pem`, `*.key`, `*.secret`.
* Scan images for accidentally embedded secrets (e.g. ECR scanning plus a secret scanner in CI).

## Proof (local)
`docs/local-run-evidence.txt`: the service connected to MySQL using a password read from a mounted file; with a
wrong password it reported `NOT_READY`; the logs contained **0** occurrences of the secret.
