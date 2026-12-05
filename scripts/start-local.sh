#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
command -v docker >/dev/null || { echo "Docker is required for this helper. Install Docker or start PostgreSQL manually."; exit 1; }
docker compose -f "$ROOT/docker-compose.yml" up -d postgres
printf '\nPostgreSQL is starting. In another terminal run:\n  cd %s/backend && mvn spring-boot:run\n  cd %s/frontend && npm install && npm start\n' "$ROOT" "$ROOT"
