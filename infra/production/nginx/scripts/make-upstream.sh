#!/bin/sh
# Writes the API upstream from API_HOSTS before nginx starts.
set -eu

{
  echo "upstream adopet_api {"
  for host in $(echo "$API_HOSTS" | tr ',' ' '); do
    echo "    server $host:8080 max_fails=3 fail_timeout=10s;"
  done
  echo "    keepalive 16;"
  echo "}"
} > /etc/nginx/conf.d/upstream.conf
