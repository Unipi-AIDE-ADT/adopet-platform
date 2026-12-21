#!/usr/bin/env bash
# Run on a MongoDB VM (cron). Dumps the replica set, preferring a secondary.
set -euo pipefail
cd "$(dirname "$0")/.."

get() { grep -E "^$1=" .env | cut -d= -f2-; }
DIR="$(get BACKUP_DIR)/mongodb"
KEEP_DAYS=$(get BACKUP_KEEP_DAYS)
STAMP=$(date +%Y%m%d-%H%M%S)
mkdir -p "$DIR"

bash compose.sh exec -T mongo sh -c \
  'mongodump --quiet --archive --gzip --uri "mongodb://$MONGO_ROOT_USERNAME:$MONGO_ROOT_PASSWORD@localhost:27017/?authSource=admin&replicaSet=rs0&readPreference=secondaryPreferred"' \
  > "$DIR/adopet-$STAMP.archive.gz"

find "$DIR" -name 'adopet-*.archive.gz' -mtime +"${KEEP_DAYS:-7}" -delete
echo "$DIR/adopet-$STAMP.archive.gz"
