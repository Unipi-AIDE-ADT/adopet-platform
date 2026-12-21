#!/usr/bin/env bash
# docker compose with .env, host.env and this VM's profiles. Usage: ./compose.sh up -d
set -euo pipefail
cd "$(dirname "$0")"
[ -f .env ] || { echo ".env is missing (copy .env.example)"; exit 1; }
[ -f host.env ] || { echo "host.env is missing (copy host.env.example)"; exit 1; }
COMPOSE_PROFILES=$(grep -E '^COMPOSE_PROFILES=' host.env | cut -d= -f2-)
export COMPOSE_PROFILES
exec docker compose --env-file .env --env-file host.env "$@"
