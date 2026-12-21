#!/usr/bin/env bash
# Creates secrets/mongo-keyfile. Run once, then copy the same file to every MongoDB VM.
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p secrets
if [ -f secrets/mongo-keyfile ]; then
  echo "secrets/mongo-keyfile already exists"
  exit 0
fi
openssl rand -base64 756 > secrets/mongo-keyfile
chmod 600 secrets/mongo-keyfile
echo "Created secrets/mongo-keyfile"
