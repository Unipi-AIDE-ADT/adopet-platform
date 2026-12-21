#!/bin/sh
# Written on first start only; Sentinel keeps its own state in this file afterwards.
set -eu

CONF=/data/sentinel.conf

if [ ! -f "$CONF" ]; then
  cat > "$CONF" <<EOF
port 26379
bind 127.0.0.1 $HOST_IP
sentinel announce-ip $HOST_IP
sentinel announce-port 26379
sentinel monitor adopet $REDIS_PRIMARY_HOST 6379 $REDIS_SENTINEL_QUORUM
sentinel auth-pass adopet $REDIS_PASSWORD
sentinel down-after-milliseconds adopet 5000
sentinel failover-timeout adopet 60000
sentinel parallel-syncs adopet 1
EOF
fi

exec redis-sentinel "$CONF"
