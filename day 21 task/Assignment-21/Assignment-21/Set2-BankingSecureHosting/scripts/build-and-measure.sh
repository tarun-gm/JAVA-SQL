#!/usr/bin/env bash
# Builds the image and records build output + final image size into docs/container-build-output.txt
# Requires Docker (or Podman with the docker alias). Run from the project root.
set -euo pipefail
IMAGE=${1:-statement-service:1.0.0}
OUT=docs/container-build-output.txt

{
  echo "# Build date: $(date -u +%FT%TZ)"
  echo "\$ docker build -t $IMAGE ."
  docker build --progress=plain -t "$IMAGE" . 2>&1
  echo
  echo "\$ docker images $IMAGE"
  docker images "$IMAGE"
  echo
  echo "\$ docker image inspect $IMAGE --format 'Size: {{.Size}} bytes'"
  docker image inspect "$IMAGE" --format 'Size: {{.Size}} bytes'
  echo
  echo "\$ docker history $IMAGE"
  docker history "$IMAGE"
  echo
  echo "\$ docker run --rm --entrypoint id $IMAGE   # must NOT be uid=0"
  docker run --rm --entrypoint id "$IMAGE"
} | tee "$OUT"
