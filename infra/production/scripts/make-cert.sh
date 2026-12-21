#!/usr/bin/env bash
# Creates a self-signed certificate for PUBLIC_IP in certs/. Run on the nginx VM.
set -euo pipefail
cd "$(dirname "$0")/.."
PUBLIC_IP=$(grep -E '^PUBLIC_IP=' .env | cut -d= -f2-)
mkdir -p certs
openssl req -x509 -newkey rsa:2048 -sha256 -days 825 -nodes \
  -keyout certs/adopet.key -out certs/adopet.crt \
  -subj "/CN=$PUBLIC_IP" -addext "subjectAltName=IP:$PUBLIC_IP"
chmod 644 certs/adopet.crt
chmod 640 certs/adopet.key
openssl x509 -in certs/adopet.crt -noout -subject -ext subjectAltName -enddate
