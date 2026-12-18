#!/usr/bin/env bash
# Local demo of "secret supplied at run time, not in the image":
# the password lives in a file on the host and is mounted read-only into the container.
set -euo pipefail
IMAGE=${1:-statement-service:1.0.0}
umask 077
printf '%s' "${DB_PASSWORD:?export DB_PASSWORD first}" > /tmp/db_password
docker run --rm -p 8080:8080 \
  -e DB_URL="${DB_URL:?export DB_URL first}" -e DB_USER="${DB_USER:?export DB_USER first}" \
  -e DB_PASSWORD_FILE=/run/secrets/db_password \
  -v /tmp/db_password:/run/secrets/db_password:ro \
  --read-only --tmpfs /tmp --cap-drop ALL --security-opt no-new-privileges \
  "$IMAGE"
