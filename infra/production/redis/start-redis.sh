#!/bin/sh
# One primary, replicas everywhere else. After a failover only Sentinel knows the primary, so it is asked first;
# REDIS_PRIMARY_HOST counts when no Sentinel answers, as on the very first start.
set -eu

primary="$REDIS_PRIMARY_HOST"
for sentinel in $(echo "${SENTINEL_HOSTS:-}" | tr ',' ' '); do
  answer=$(timeout 2 redis-cli -h "$sentinel" -p 26379 --raw sentinel get-master-addr-by-name adopet 2>/dev/null | head -n 1) || true
  case "$answer" in
    "" | *[!0-9.]*) ;;                       # no answer, or an error message instead of an IP
    *) primary="$answer"; break ;;
  esac
done

set -- --bind 127.0.0.1 "$HOST_IP" --port 6379 \
  --requirepass "$REDIS_PASSWORD" --masterauth "$REDIS_PASSWORD" \
  --replica-announce-ip "$HOST_IP" \
  --appendonly yes --appendfsync everysec \
  --maxmemory "$REDIS_MAXMEMORY" --maxmemory-policy volatile-ttl

if [ "$HOST_IP" != "$primary" ]; then
  set -- "$@" --replicaof "$primary" 6379
fi

exec redis-server "$@"
