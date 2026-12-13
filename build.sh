#!/bin/sh
# Build The Oregon Trail Android APK in Docker (Dual-Mode):
#   Clean-Room Lazy JIT APK (zero game files needed at build time):
#     ./build.sh --lazy
#   Self-Build AOT APK (precompiled ARM64 AOT + Lazy-JIT fallback from your own PC copy):
#     ./build.sh "/path/to/The Oregon Trail"
#     ./build.sh "/path/to/TheOregonTrail_Win64_Shipping.exe"
# Optional env: JOBS=8, FORCE=1, IMAGE=oregontrail-build,
#               OREGONTRAIL_KEYSTORE, OREGONTRAIL_KEYSTORE_PASSWORD,
#               OREGONTRAIL_KEY_ALIAS, OREGONTRAIL_KEY_PASSWORD
set -e
ROOT=$(cd "$(dirname "$0")" && pwd)
IMAGE=${IMAGE:-oregontrail-build}

if ! docker image inspect "$IMAGE" >/dev/null 2>&1; then
  echo "== building Docker image $IMAGE (first run only)"
  docker build -t "$IMAGE" "$ROOT/docker"
fi

if [ -z "${1:-}" ] || [ "${1:-}" = "--lazy" ]; then
  exec docker run --rm \
    -v "$ROOT":/w \
    -w /w \
    -e JOBS="${JOBS:-$(nproc 2>/dev/null || echo 8)}" \
    -e FORCE="${FORCE:-}" \
    -e OREGONTRAIL_KEYSTORE="${OREGONTRAIL_KEYSTORE:-}" \
    -e OREGONTRAIL_KEYSTORE_PASSWORD="${OREGONTRAIL_KEYSTORE_PASSWORD:-}" \
    -e OREGONTRAIL_KEY_ALIAS="${OREGONTRAIL_KEY_ALIAS:-}" \
    -e OREGONTRAIL_KEY_PASSWORD="${OREGONTRAIL_KEY_PASSWORD:-}" \
    "$IMAGE" sh tools/build.sh --lazy
fi

GAME_IN=$(cd "$(dirname "$1")" && pwd)/$(basename "$1")
if [ -f "$GAME_IN" ]; then
  GAME_DIR=$(dirname "$GAME_IN")
  GAME_TARGET="/game/$(basename "$GAME_IN")"
elif [ -d "$GAME_IN" ]; then
  GAME_DIR="$GAME_IN"
  GAME_TARGET="/game"
else
  echo "error: path not found: $1" >&2
  exit 1
fi

exec docker run --rm \
  -v "$ROOT":/w \
  -v "$GAME_DIR":/game:ro \
  -w /w \
  -e JOBS="${JOBS:-$(nproc 2>/dev/null || echo 8)}" \
  -e FORCE="${FORCE:-}" \
  -e OREGONTRAIL_KEYSTORE="${OREGONTRAIL_KEYSTORE:-}" \
  -e OREGONTRAIL_KEYSTORE_PASSWORD="${OREGONTRAIL_KEYSTORE_PASSWORD:-}" \
  -e OREGONTRAIL_KEY_ALIAS="${OREGONTRAIL_KEY_ALIAS:-}" \
  -e OREGONTRAIL_KEY_PASSWORD="${OREGONTRAIL_KEY_PASSWORD:-}" \
  "$IMAGE" sh tools/build.sh "$GAME_TARGET"
