#!/usr/bin/env bash
# Run on the Neo4j VM (cron). Neo4j Community dumps only a stopped database, so it stops briefly.
set -euo pipefail
cd "$(dirname "$0")/.."

get() { grep -E "^$1=" .env | cut -d= -f2-; }
DIR="$(get BACKUP_DIR)/neo4j"
KEEP_DAYS=$(get BACKUP_KEEP_DAYS)
STAMP=$(date +%Y%m%d-%H%M%S)
mkdir -p "$DIR"
chown 7474:7474 "$DIR"
rm -f "$DIR/neo4j.dump"

bash compose.sh stop neo4j
trap 'bash compose.sh start neo4j' EXIT
bash compose.sh run --rm --no-deps -T -v "$DIR:/backups" neo4j \
  neo4j-admin database dump neo4j --to-path=/backups
mv "$DIR/neo4j.dump" "$DIR/neo4j-$STAMP.dump"

find "$DIR" -name 'neo4j-*.dump' -mtime +"${KEEP_DAYS:-7}" -delete
echo "$DIR/neo4j-$STAMP.dump"
