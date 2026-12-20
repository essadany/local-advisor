#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

POM="backend/localadvisor/pom.xml"
PACKAGE_JSON="frontend/package.json"
PACKAGE_LOCK="frontend/package-lock.json"

usage() {
  cat <<'EOF'
Usage:
  ./scripts/release.sh bump <patch|minor|major|X.Y.Z> [--push]
  ./scripts/release.sh release [--push]
  ./scripts/release.sh check

Commands:
  bump     Update backend/localadvisor/pom.xml, frontend/package.json and
           frontend/package-lock.json, then commit.
  release  Tag the current version as vX.Y.Z (and push with --push).
  check    Verify that version files match (and match CI_COMMIT_TAG when set).

Options:
  --push   Push the branch/tag to origin.
EOF
}

die() {
  printf 'error: %s\n' "$*" >&2
  exit 1
}

require_clean_tree() {
  [ -z "$(git status --porcelain)" ] || die "working tree is not clean; commit or stash changes first"
}

require_release_branch() {
  local branch
  branch="$(git rev-parse --abbrev-ref HEAD)"
  case "$branch" in
    master|main) ;;
    *) die "release must run from master or main (current: $branch)" ;;
  esac
}

package_version() {
  node -p "require('./$PACKAGE_JSON').version"
}

lock_version() {
  node -p "require('./$PACKAGE_LOCK').packages[''].version"
}

pom_version() {
  awk '/<artifactId>localadvisor<\/artifactId>/{getline; gsub(/.*<version>|<\/version>.*/, ""); print; exit}' "$POM"
}

validate_version() {
  [[ "$1" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || die "invalid version '$1' (expected X.Y.Z)"
}

bump_version() {
  local current="$1" part="$2" major minor patch
  current="${current%%-*}"
  IFS=. read -r major minor patch <<< "$current"
  case "$part" in
    major) major=$((major + 1)); minor=0; patch=0 ;;
    minor) minor=$((minor + 1)); patch=0 ;;
    patch) patch=$((patch + 1)) ;;
    *) die "invalid bump '$part' (expected patch, minor, major or X.Y.Z)" ;;
  esac
  printf '%s.%s.%s\n' "$major" "$minor" "$patch"
}

set_versions() {
  local version="$1"
  (cd frontend && npm version --no-git-tag-version --allow-same-version "$version" >/dev/null)
  RELEASE_VERSION="$version" perl -0777 -pi -e 's{(<artifactId>localadvisor</artifactId>\s*<version>)[^<]+(</version>)}{$1$ENV{RELEASE_VERSION}$2}' "$POM"
  [ "$(package_version)" = "$version" ] || die "failed to update $PACKAGE_JSON"
  [ "$(lock_version)" = "$version" ] || die "failed to update $PACKAGE_LOCK"
  [ "$(pom_version)" = "$version" ] || die "failed to update $POM"
}

commit_bump() {
  local version="$1"
  git add "$POM" "$PACKAGE_JSON" "$PACKAGE_LOCK"
  git commit -m "chore: bump version to $version"
}

push_branch() {
  git push origin HEAD
}

push_tag() {
  git push origin "$1"
}

cmd_bump() {
  local target="${1:-}" push="${2:-false}" current next
  [ -n "$target" ] || die "missing bump (patch, minor, major or X.Y.Z)"
  require_clean_tree
  current="$(package_version)"
  case "$target" in
    patch|minor|major) next="$(bump_version "$current" "$target")" ;;
    *) validate_version "$target"; next="$target" ;;
  esac
  [ "$next" != "$current" ] || die "version is already $next"
  set_versions "$next"
  commit_bump "$next"
  echo "Version bumped: $current -> $next"
  if [ "$push" = true ]; then
    push_branch
  fi
}

cmd_release() {
  local push="${1:-false}" version tag
  require_clean_tree
  require_release_branch
  version="$(package_version)"
  validate_version "$version"
  [ "$(pom_version)" = "$version" ] || die "$POM version ($(pom_version)) does not match $PACKAGE_JSON ($version)"
  [ "$(lock_version)" = "$version" ] || die "$PACKAGE_LOCK version ($(lock_version)) does not match $PACKAGE_JSON ($version)"
  tag="v$version"
  git rev-parse -q --verify "refs/tags/$tag" >/dev/null && die "tag $tag already exists"
  git tag -a "$tag" -m "Release $tag"
  echo "Tagged $tag"
  if [ "$push" = true ]; then
    push_branch
    push_tag "$tag"
  else
    echo "Next: git push origin HEAD && git push origin $tag"
  fi
}

cmd_check() {
  local pkg lock pom expected
  pkg="$(package_version)"
  lock="$(lock_version)"
  pom="$(pom_version)"
  [ "$pkg" = "$lock" ] || die "$PACKAGE_LOCK version ($lock) does not match $PACKAGE_JSON ($pkg)"
  if [ -n "${CI_COMMIT_TAG:-}" ]; then
    expected="${CI_COMMIT_TAG#v}"
    [ "$pkg" = "$expected" ] || die "$PACKAGE_JSON version ($pkg) does not match tag $CI_COMMIT_TAG"
    [ "$pom" = "$expected" ] || die "$POM version ($pom) does not match tag $CI_COMMIT_TAG"
  fi
  echo "Versions OK: package=$pkg lock=$lock pom=$pom"
}

parse_args() {
  PUSH=false
  ARGS=()
  local arg
  for arg in "$@"; do
    case "$arg" in
      --push) PUSH=true ;;
      -h|--help) usage; exit 0 ;;
      *) ARGS+=("$arg") ;;
    esac
  done
}

main() {
  parse_args "$@"
  local command="${ARGS[0]:-}"
  case "$command" in
    bump) cmd_bump "${ARGS[1]:-}" "$PUSH" ;;
    release) cmd_release "$PUSH" ;;
    check) cmd_check ;;
    "") usage ;;
    *) usage; exit 1 ;;
  esac
}

main "$@"
