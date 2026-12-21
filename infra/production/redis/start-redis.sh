#!/bin/sh
# Primary on REDIS_PRIMARY_HOST, replica everywhere else.
set -eu

set -- --bind 127.0.0.1 "$HOST_IP" --port 6379 \
  --requirepass "$REDIS_PASSWORD" --masterauth "$REDIS_PASSWORD" \
  --replica-announce-ip "$HOST_IP" \
  --appendonly yes --appendfsync everysec \
  --maxmemory "$REDIS_MAXMEMORY" --maxmemory-policy volatile-ttl

if [ "$HOST_IP" != "$REDIS_PRIMARY_HOST" ]; then
  set -- "$@" --replicaof "$REDIS_PRIMARY_HOST" 6379
fi

exec redis-server "$@"
