#!/bin/sh
# MinIO local cho backend (phai chay truoc khi bat backend)
cd "$(dirname "$0")" || exit 1
get() { grep "^$1=" .env.local | tail -1 | cut -d= -f2-; }
MINIO_ROOT_USER=$(get MINIO_ACCESS_KEY) MINIO_ROOT_PASSWORD=$(get MINIO_SECRET_KEY) \
  exec minio server ../data/minio-local --address 127.0.0.1:9000 --console-address 127.0.0.1:9001
