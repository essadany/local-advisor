#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

usage() {
  cat <<'EOF'
Usage:
  ./scripts/deploy.sh <preprod|prod> [--check]

Reads deploy/<env>.conf and deploy/<env>.env, then pulls and starts the
matching Compose project. Use --check to validate configuration only.
EOF
}

die() {
  printf 'error: %s\n' "$*" >&2
  exit 1
}

ENV_NAME="${1:-}"
CHECK=false

if [ -n "${2:-}" ]; then
  [ "$2" = "--check" ] || { usage; exit 1; }
  CHECK=true
fi

case "$ENV_NAME" in
  preprod|prod) ;;
  *) usage; exit 1 ;;
esac

CONF="deploy/$ENV_NAME.conf"
SECRETS="deploy/$ENV_NAME.env"

[ -f "$CONF" ] || die "missing $CONF"
[ -f "$SECRETS" ] || die "missing $SECRETS (copy deploy/$ENV_NAME.env.example to $SECRETS and fill secrets)"

set -a
# shellcheck source=/dev/null
. "$CONF"
# shellcheck source=/dev/null
. "$SECRETS"
set +a

for var in COMPOSE_PROJECT REGISTRY_IMAGE IMAGE_TAG FRONTEND_PORT POSTGRES_DB POSTGRES_USER DB_URL DB_PASSWORD JWT_SECRET; do
  [ -n "${!var:-}" ] || die "missing $var in $CONF or $SECRETS"
done

[ "$IMAGE_TAG" != "CHANGE_ME" ] || die "set IMAGE_TAG in $CONF"
[[ "$IMAGE_TAG" =~ ^v[0-9]+\.[0-9]+\.[0-9]+(-[0-9A-Za-z.-]+)?$ ]] || die "invalid IMAGE_TAG '$IMAGE_TAG' (expected vX.Y.Z)"
[ "$DB_PASSWORD" != "change_me" ] || die "set DB_PASSWORD in $SECRETS"
[ "$JWT_SECRET" != "change_me_at_least_32_characters_long" ] || die "set JWT_SECRET in $SECRETS"

if [ -n "${REGISTRY_USER:-}" ] || [ -n "${REGISTRY_TOKEN:-}" ]; then
  [ -n "${REGISTRY_USER:-}" ] && [ -n "${REGISTRY_TOKEN:-}" ] || die "set both REGISTRY_USER and REGISTRY_TOKEN"
fi

compose() {
  docker compose -p "$COMPOSE_PROJECT" -f "$ROOT_DIR/deploy/docker-compose.yml" "$@"
}

compose config -q

if [ "$CHECK" = true ]; then
  echo "Configuration OK: $ENV_NAME ($IMAGE_TAG)"
  exit 0
fi

if [ -n "${REGISTRY_USER:-}" ]; then
  printf '%s' "$REGISTRY_TOKEN" | docker login "${REGISTRY_IMAGE%%/*}" -u "$REGISTRY_USER" --password-stdin >/dev/null
fi

echo "Deploying $ENV_NAME with $IMAGE_TAG"
compose pull
compose up -d --remove-orphans
compose ps
