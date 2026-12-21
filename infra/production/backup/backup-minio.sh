#!/usr/bin/env bash
# Run on the MinIO VM (cron). Archives the photo volume.
set -euo pipefail
cd "$(dirname "$0")/.."

get() { grep -E "^$1=" .env | cut -d= -f2-; }
DIR="$(get BACKUP_DIR)/minio"
KEEP_DAYS=$(get BACKUP_KEEP_DAYS)
STAMP=$(date +%Y%m%d-%H%M%S)
mkdir -p "$DIR"

docker run --rm -v adopet_minio-data:/data:ro -v "$DIR:/backups" alpine:3.23 \
  tar czf "/backups/minio-$STAMP.tar.gz" -C /data .

find "$DIR" -name 'minio-*.tar.gz' -mtime +"${KEEP_DAYS:-7}" -delete
echo "$DIR/minio-$STAMP.tar.gz"
