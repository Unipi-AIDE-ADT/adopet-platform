#!/usr/bin/env bash
# Configures ufw for the services in this VM's COMPOSE_PROFILES. Usage: sudo ./scripts/firewall.sh [--dry-run]
set -euo pipefail
cd "$(dirname "$0")/.."

get() { grep -E "^$1=" "$2" | cut -d= -f2-; }
PROFILES=",$(get COMPOSE_PROFILES host.env),"
CLUSTER_HOSTS=$(get CLUSTER_HOSTS .env)
ADOPTER_PORT=$(get ADOPTER_PORT .env)
ADMIN_PORT=$(get ADMIN_PORT .env)

rules=("default deny incoming" "default allow outgoing" "allow OpenSSH")
has() { [[ "$PROFILES" == *",$1,"* ]]; }
peers() {
  for peer in ${CLUSTER_HOSTS//,/ }; do
    rules+=("allow from $peer to any port $1 proto tcp")
  done
}

has mongo && peers 27017
has redis && peers 6379
has sentinel && peers 26379
has neo4j && peers 7687
has minio && peers 9000
has api && peers 8080
if has nginx; then
  rules+=("allow 80/tcp" "allow ${ADOPTER_PORT:-443}/tcp" "allow ${ADMIN_PORT:-8443}/tcp")
fi

for rule in "${rules[@]}"; do
  echo "ufw $rule"
  if [ "${1:-}" != "--dry-run" ]; then
    # shellcheck disable=SC2086
    ufw $rule > /dev/null
  fi
done

if [ "${1:-}" != "--dry-run" ]; then
  ufw --force enable
  ufw status numbered
fi
