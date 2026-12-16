#!/usr/bin/env bash
set -euo pipefail
shopt -s nullglob
files=(build/outputs/apk/debug/*-debug.apk)
if (( ${#files[@]} != 1 )); then
  echo "Expected one debug APK, found ${#files[@]}" >&2
  exit 1
fi
tools="${ANDROID_HOME:?Set ANDROID_HOME}/build-tools/35.0.0"
"$tools/apksigner" verify --verbose --print-certs "${files[0]}"
sha256sum "${files[0]}"
