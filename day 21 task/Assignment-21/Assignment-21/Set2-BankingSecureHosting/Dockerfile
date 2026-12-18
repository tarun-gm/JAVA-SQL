# syntax=docker/dockerfile:1

# ---------- Stage 1: build (JDK + Maven, discarded after the build) ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Copy only the pom first so the dependency layer is cached until pom.xml changes
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q package -DskipTests

# ---------- Stage 2: runtime (JRE only, no Maven, no source, no compiler) ----------
FROM eclipse-temurin:21-jre-alpine

# Non-root user with a fixed UID/GID (needed for Kubernetes/ECS "runAsNonRoot" checks) and no login shell
RUN addgroup -S -g 10001 app && adduser -S -u 10001 -G app -H -s /sbin/nologin app

WORKDIR /app
COPY --from=build --chown=10001:10001 /build/target/statement-service.jar ./statement-service.jar
COPY --from=build --chown=10001:10001 /build/target/lib ./lib

USER 10001:10001
EXPOSE 8080

# No credentials here. DB_URL / DB_USER / DB_PASSWORD (or DB_PASSWORD_FILE) are supplied at run time.
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"

HEALTHCHECK --interval=30s --timeout=3s --start-period=20s --retries=3 \
  CMD wget -q -O /dev/null http://127.0.0.1:8080/health || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar statement-service.jar"]
