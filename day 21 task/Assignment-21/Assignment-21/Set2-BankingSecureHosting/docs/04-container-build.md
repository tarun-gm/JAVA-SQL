# Task 4 – Containerising the Java application

Files: `Dockerfile`, `.dockerignore`, `pom.xml`, `src/…`, `scripts/build-and-measure.sh`

## Dockerfile design
| Feature | Why |
|---|---|
| **Multi-stage build** – stage 1 `maven:3.9-eclipse-temurin-21`, stage 2 `eclipse-temurin:21-jre-alpine` | The final image has only a JRE + the jar: no Maven, no compiler, no source code → smaller and a smaller attack surface. |
| `pom.xml` copied and dependencies resolved **before** `src/` | Docker caches the dependency layer; rebuilds after a code change are fast. |
| **Non-root user** `app` (UID/GID 10001, no login shell), `USER 10001:10001` | Container compromise does not give root; numeric UID satisfies Kubernetes/ECS `runAsNonRoot` checks. |
| Alpine JRE base | Small base image. |
| `HEALTHCHECK` on `/health` | Orchestrator can restart an unhealthy container. |
| `-XX:MaxRAMPercentage=75`, `ExitOnOutOfMemoryError` | JVM sizes itself from the container limit; fails fast instead of hanging. |
| **No secrets anywhere** (see `05-secrets.md`) | Credentials are injected at run time. |
| `.dockerignore` excludes `.git`, `target/`, `.env`, keys | Nothing sensitive or unnecessary enters the build context. |

## Build and measure (run on a machine with Docker)
```bash
./scripts/build-and-measure.sh statement-service:1.0.0
```
The script writes the full build log, `docker images`, the exact image size in bytes, `docker history` and a
`uid` check (must not be 0) to **`docs/container-build-output.txt`** – attach that file as the build-output deliverable.

## Image size
> **Status: not measured in the authoring environment.** The sandbox used to prepare this assignment has no
> Docker daemon and no access to a container registry, so the image could not be built there. The numbers
> below are an **estimate**, not a measurement – replace them with the figure from `docs/container-build-output.txt`.

| Component | Approx. size |
|---|---|
| `eclipse-temurin:21-jre-alpine` base (OS + JRE) | ~ 150–190 MB (dominant part) |
| MySQL Connector/J (`lib/`) | ~ 2–3 MB |
| Application jar | **4.4 KB** (measured: 4,449 bytes) |
| **Expected final image** | **≈ 160–195 MB** |

Measured in the sandbox: the application jar is 4,449 bytes and runs correctly – see `local-run-evidence.txt`.

**Ways to shrink further (optional):** build a trimmed runtime with `jlink` (only needed modules), or use a
distroless/Chainguard Java image; typically this cuts the runtime part substantially. Always rebuild and
re-measure after changing the base image.

## Verifying the image after building
```bash
docker run --rm --entrypoint id statement-service:1.0.0           # uid=10001(app) – not root
docker history statement-service:1.0.0 | grep -i -E "pass|secret|key"   # should print nothing
docker run --rm -p 8080:8080 -e DB_URL=... -e DB_USER=... -e DB_PASSWORD=... statement-service:1.0.0
curl localhost:8080/health
```
