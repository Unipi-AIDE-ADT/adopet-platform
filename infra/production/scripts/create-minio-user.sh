#!/usr/bin/env bash
# Creates the API's MinIO user, limited to the photo bucket. Run on the MinIO VM once MinIO is up.
set -euo pipefail
cd "$(dirname "$0")/.."

get() { grep -E "^$1=" .env | cut -d= -f2-; }
MC_IMAGE=$(get MC_IMAGE)
MINIO_ACCESS_KEY=$(get MINIO_ACCESS_KEY)
MINIO_SECRET_KEY=$(get MINIO_SECRET_KEY)
MINIO_BUCKET=$(get MINIO_BUCKET)
HOST_IP=$(grep -E '^HOST_IP=' host.env | cut -d= -f2-)
export MC_HOST_adopet="http://$(get MINIO_ROOT_USER):$(get MINIO_ROOT_PASSWORD)@$HOST_IP:9000"

policy=$(mktemp)
trap 'rm -f "$policy"' EXIT
sed "s/animal-photos/${MINIO_BUCKET:-animal-photos}/g" minio/api-policy.json > "$policy"

mc() { docker run --rm --network host -e MC_HOST_adopet -v "$policy:/policy.json:ro" "$MC_IMAGE" "$@"; }

mc admin policy create adopet adopet-photos /policy.json || true
mc admin user add adopet "$MINIO_ACCESS_KEY" "$MINIO_SECRET_KEY"
mc admin policy attach adopet adopet-photos --user "$MINIO_ACCESS_KEY" || true
mc admin user info adopet "$MINIO_ACCESS_KEY"
