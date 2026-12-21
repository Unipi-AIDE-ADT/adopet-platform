#!/bin/sh
set -eu

mongo_hosts="$MONGO_PRIMARY_HOST:27017"
for host in "${MONGO_SECONDARY1_HOST:-}" "${MONGO_SECONDARY2_HOST:-}"; do
  if [ -n "$host" ]; then mongo_hosts="$mongo_hosts,$host:27017"; fi
done
export MONGODB_URI="mongodb://adopet:$MONGO_APP_PASSWORD@$mongo_hosts/adopet?replicaSet=rs0&authSource=adopet&w=majority&readPreference=primaryPreferred"

export REDIS_HOST="$REDIS_PRIMARY_HOST"
if [ -n "${SENTINEL_HOSTS:-}" ]; then
  export SPRING_DATA_REDIS_SENTINEL_MASTER=adopet
  SPRING_DATA_REDIS_SENTINEL_NODES=$(echo "$SENTINEL_HOSTS" | sed 's/,/:26379,/g'):26379
  export SPRING_DATA_REDIS_SENTINEL_NODES
fi

export SPRING_PROFILES_ACTIVE=prod
export SERVER_ADDRESS="$HOST_IP"
export SERVER_PORT=8080
export SERVER_FORWARD_HEADERS_STRATEGY=native
export SPRINGDOC_API_DOCS_ENABLED=false
export SPRINGDOC_SWAGGER_UI_ENABLED=false

exec java -jar /app/app.jar
