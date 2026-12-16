#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/../.."

docker compose --env-file stack_my_settings --profile tools build jshell
exec docker compose --env-file stack_my_settings --profile tools run --rm jshell
