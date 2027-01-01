#!/usr/bin/env bash
# Fetches the TinyASR model assets required to build this fork.
#
# The assets are not committed to the repository (they are ~40 MB and are excluded via
# .gitignore). They are downloaded from the official TelegramMessenger/TinyASR Hugging Face
# repo, decompressed into shared/src/main/assets/tinyasr/, and verified against SHA-256
# checksums (the same ones checked at build time by the :shared:verifyTinyAsrAssets Gradle task).
#
# Usage:
#   ./scripts/fetch-tinyasr-assets.sh [CACHE_DIR]
#
#   CACHE_DIR  optional directory used to keep the downloaded .gz files between runs
#              (default: ${TINYASR_ASSETS_CACHE:-$HOME/.cache/tinyasr-assets}).
#              Set TINYASR_ASSETS_DIR to override the destination directory (default:
#              <repo>/shared/src/main/assets/tinyasr).
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DEST="${TINYASR_ASSETS_DIR:-$REPO_ROOT/shared/src/main/assets/tinyasr}"
CACHE="${1:-${TINYASR_ASSETS_CACHE:-$HOME/.cache/tinyasr-assets}}"
HF_BASE="https://huggingface.co/TelegramMessenger/TinyASR/resolve/main/models"

# name|sha256 of the decompressed file
ASSETS=(
  "en-ru-uk.tzf|78ab8bfdf294829dcc804ec9403283bb9ce4e69483ea59812c49ea5934b7ee69"
  "silero_vad.onnx|f6f4407b41e05e277e7f5cfd9b9ae957b1dfe763c6076a934734c0b448e09b31"
)

sha256_of() {
  if command -v sha256sum >/dev/null 2>&1; then
    sha256sum "$1" | awk '{print $1}'
  else
    shasum -a 256 "$1" | awk '{print $1}'
  fi
}

command -v curl >/dev/null 2>&1 || { echo "curl is required" >&2; exit 1; }

mkdir -p "$DEST" "$CACHE"

for entry in "${ASSETS[@]}"; do
  name="${entry%%|*}"
  expected="${entry##*|}"
  out="$DEST/$name"
  gz="$CACHE/$name.gz"

  if [ -f "$out" ] && [ "$(sha256_of "$out")" = "$expected" ]; then
    echo "OK      $name (already present, checksum verified)"
    continue
  fi

  if [ ! -f "$gz" ]; then
    echo "Fetch   $name.gz from Hugging Face..."
    curl -fL --retry 3 -o "$gz.part" "$HF_BASE/$name.gz"
    mv "$gz.part" "$gz"
  else
    echo "Cache   $name.gz ($gz)"
  fi

  echo "Extract $name..."
  if ! gunzip -c "$gz" > "$out.part"; then
    rm -f "$out.part" "$gz"
    echo "ERROR: failed to decompress cached $gz (corrupt?); deleted it so the next run re-downloads it" >&2
    exit 1
  fi
  actual="$(sha256_of "$out.part")"
  if [ "$actual" != "$expected" ]; then
    rm -f "$out.part"
    echo "ERROR: checksum mismatch for $name: expected $expected, got $actual" >&2
    echo "       deleting cached $gz so the next run re-downloads it" >&2
    rm -f "$gz"
    exit 1
  fi
  mv "$out.part" "$out"
  echo "OK      $name ($(wc -c < "$out" | tr -d ' ') bytes, sha256 verified)"
done

echo "All TinyASR assets ready in: $DEST"