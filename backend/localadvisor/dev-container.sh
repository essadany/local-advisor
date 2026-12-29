#!/usr/bin/env bash
set -euo pipefail

cd /app

snapshot() {
  find src/main pom.xml -type f -printf '%T@ %s %p\n' 2>/dev/null | sort | sha256sum
}

last="$(snapshot)"

mvn -B spring-boot:run &
app_pid=$!

cleanup() {
  kill -TERM "$app_pid" 2>/dev/null || true
  wait "$app_pid" 2>/dev/null || true
}
trap cleanup EXIT
trap 'exit 0' INT TERM

while kill -0 "$app_pid" 2>/dev/null; do
  sleep 1
  current="$(snapshot)"
  if [ "$current" != "$last" ]; then
    last="$current"
    mvn -B -q -DskipTests compile || echo "Compilation failed; waiting for changes" >&2
  fi
done

wait "$app_pid"
