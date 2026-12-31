#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
export DOCKER_HOST=unix:///run/docker.sock
if [[ "$(docker version --format '{{.Server.Platform.Name}}')" != "Docker Engine - Community" ]]; then
  echo "Le moteur Docker natif Ubuntu est requis" >&2
  exit 1
fi
export SONAR_DB_PASSWORD="${SONAR_DB_PASSWORD:?Définir SONAR_DB_PASSWORD dans le terminal Ubuntu}"
exec docker compose "$@"
