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
  ./scripts/release.sh bump [patch|minor|major|X.Y.Z] [--push]
  ./scripts/release.sh release [--push]
  ./scripts/release.sh check
  ./scripts/release.sh deploy <preprod|prod> [vX.Y.Z] [--check]

Commands:
  bump     Propose the next version (patch by default), create a release
           branch when on master/main, ask for confirmation, update version
           files and commit. Merge the resulting MR before releasing.
  release  Verify master is up to date with origin, tag the current version
           as vX.Y.Z on the merged commit (and push with --push).
  check    Verify that package.json, package-lock.json and pom.xml match
           (and match CI_COMMIT_TAG when set).
  deploy   Set IMAGE_TAG from the current version (or the given tag), pull
           images and start the project. Actual deployment requires master/main.

Options:
  --push   Push the branch/tag to origin.
  --check  Validate the deploy configuration without changing files or deploying.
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
    *) die "release/deploy must run from master or main (current: $branch)" ;;
  esac
}

is_release_branch() {
  case "$1" in
    master|main) return 0 ;;
    *) return 1 ;;
  esac
}

require_up_to_date() {
  local branch local_sha remote_sha
  branch="$(git rev-parse --abbrev-ref HEAD)"
  git fetch --quiet --tags origin
  remote_sha="$(git rev-parse --verify "refs/remotes/origin/$branch^{commit}" 2>/dev/null)" \
    || die "remote branch origin/$branch not found; push it first"
  local_sha="$(git rev-parse HEAD)"
  [ "$local_sha" = "$remote_sha" ] \
    || die "$branch ($local_sha) is not up to date with origin/$branch ($remote_sha); pull/merge first"
}

package_version() {
  if command -v node >/dev/null 2>&1; then
    node -p "require('./$PACKAGE_JSON').version"
  else
    sed -n 's/^[[:space:]]*"version":[[:space:]]*"\([^"]*\)".*/\1/p' "$PACKAGE_JSON" | head -n 1
  fi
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

validate_tag() {
  [[ "$1" =~ ^v[0-9]+\.[0-9]+\.[0-9]+$ ]] || die "invalid tag '$1' (expected vX.Y.Z)"
}

verify_versions() {
  local pkg lock pom expected
  pkg="$(package_version)"
  lock="$(lock_version)"
  pom="$(pom_version)"
  validate_version "$pkg"
  [ "$lock" = "$pkg" ] || die "$PACKAGE_LOCK version ($lock) does not match $PACKAGE_JSON ($pkg)"
  [ "$pom" = "$pkg" ] || die "$POM version ($pom) does not match $PACKAGE_JSON ($pkg)"
  if [ -n "${CI_COMMIT_TAG:-}" ]; then
    expected="${CI_COMMIT_TAG#v}"
    [ "$pkg" = "$expected" ] || die "$PACKAGE_JSON version ($pkg) does not match tag $CI_COMMIT_TAG"
  fi
  echo "Versions OK: package=$pkg lock=$lock pom=$pom"
}

set_conf_tag() {
  local conf="$1" tag="$2"
  IMAGE_TAG_VALUE="$tag" perl -0777 -pi -e 's/^IMAGE_TAG=.*$/IMAGE_TAG=$ENV{IMAGE_TAG_VALUE}/m' "$conf"
  grep -Fqx "IMAGE_TAG=$tag" "$conf" || die "failed to set IMAGE_TAG in $conf"
}

bump_version() {
  local current="$1" part="$2" major minor patch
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

confirm() {
  local reply
  printf '%s [y/N] ' "$1"
  IFS= read -r reply || true
  case "${reply:-}" in
    y|Y|yes|YES) return 0 ;;
    *) return 1 ;;
  esac
}

select_branch() {
  local current="$1" reply
  SELECTED_BRANCH=""
  printf 'Branche actuelle : %s\n' "$current"
  printf 'Confirmer cette branche ? [y/N] (ou saisir une autre branche) '
  IFS= read -r reply || true
  case "${reply:-}" in
    y|Y|yes|YES)
      SELECTED_BRANCH="$current"
      ;;
    ""|n|N|no|NO)
      return 1
      ;;
    *)
      git check-ref-format --branch "$reply" >/dev/null 2>&1 || die "invalid branch name '$reply'"
      SELECTED_BRANCH="$reply"
      ;;
  esac
}

cmd_bump() {
  local push=false target="" current next
  local current_branch branch
  while [ $# -gt 0 ]; do
    case "$1" in
      --push) push=true ;;
      -*) die "unknown option '$1'" ;;
      *)
        [ -z "$target" ] || die "unexpected argument '$1'"
        target="$1"
        ;;
    esac
    shift
  done
  [ -n "$target" ] || target="patch"

  require_clean_tree
  current="$(package_version)"
  validate_version "$current"
  case "$target" in
    patch|minor|major) next="$(bump_version "$current" "$target")" ;;
    *) validate_version "$target"; next="$target" ;;
  esac
  [ "$next" != "$current" ] || die "version is already $next"
  current_branch="$(git rev-parse --abbrev-ref HEAD)"

  printf 'Version actuelle : %s\nProchaine version proposée : %s\n' "$current" "$next"
  if is_release_branch "$current_branch"; then
    branch="release/v$next"
    if git show-ref --verify --quiet "refs/heads/$branch"; then
      die "branch $branch already exists; delete it or choose another release branch"
    fi
    echo "Bump via MR : la branche de release $branch sera créée depuis $current_branch"
  else
    select_branch "$current_branch" || {
      echo "Bump annulé"
      return 0
    }
    branch="$SELECTED_BRANCH"
    if is_release_branch "$branch"; then
      die "bump cannot commit directly on $branch; choose a release branch"
    fi
  fi

  if ! confirm "Confirmer le bump vers $next ?"; then
    echo "Bump annulé"
    return 0
  fi

  if [ "$branch" != "$current_branch" ]; then
    if git show-ref --verify --quiet "refs/heads/$branch"; then
      git switch --quiet "$branch"
    else
      git switch --quiet -c "$branch"
    fi
    echo "Branche active : $branch"
  fi

  set_versions "$next"
  git add "$POM" "$PACKAGE_JSON" "$PACKAGE_LOCK"
  git commit -m "chore: bump version to $next"
  echo "Version bumped: $current -> $next"
  if [ "$push" = true ]; then
    git push -u origin "$branch"
  fi
  echo "Next: merge the $branch MR into master, then from master run:"
  echo "  git pull --ff-only && ./scripts/release.sh release --push"
}

cmd_release() {
  local push=false version tag commit_sha
  while [ $# -gt 0 ]; do
    case "$1" in
      --push) push=true ;;
      *) die "unexpected argument '$1'" ;;
    esac
    shift
  done

  require_clean_tree
  require_release_branch
  require_up_to_date
  verify_versions
  version="$(package_version)"
  tag="v$version"
  if git rev-parse -q --verify "refs/tags/$tag" >/dev/null; then
    die "tag $tag already exists"
  fi
  commit_sha="$(git rev-parse HEAD)"
  git tag -a "$tag" -m "Release $tag"
  echo "Tagged $tag at $commit_sha"
  if [ "$push" = true ]; then
    git push --atomic origin HEAD "refs/tags/$tag"
  else
    echo "Next: git push --atomic origin HEAD refs/tags/$tag"
  fi
}

cmd_check() {
  [ $# -eq 0 ] || die "unexpected argument '$1'"
  verify_versions
}

cmd_deploy() {
  local env="" tag_arg="" check=false
  local conf env_file tag version compose
  while [ $# -gt 0 ]; do
    case "$1" in
      --check) check=true ;;
      -*) die "unknown option '$1'" ;;
      *)
        if [ -z "$env" ]; then
          env="$1"
        elif [ -z "$tag_arg" ]; then
          tag_arg="$1"
        else
          die "unexpected argument '$1'"
        fi
        ;;
    esac
    shift
  done
  case "$env" in
    preprod|prod) ;;
    *) die "missing or invalid environment (expected preprod or prod)" ;;
  esac

  conf="deploy/$env.conf"
  env_file="deploy/$env.env"
  [ -f "$conf" ] || die "missing $conf"
  [ -f "$env_file" ] || die "missing $env_file (copy deploy/$env.env.example)"
  set -a
  # shellcheck disable=SC1090
  . "$conf"
  # shellcheck disable=SC1090
  . "$env_file"
  set +a

  if [ -n "$tag_arg" ]; then
    tag="$tag_arg"
  else
    version="$(package_version)"
    validate_version "$version"
    tag="v$version"
  fi
  validate_tag "$tag"

  for var in COMPOSE_PROJECT REGISTRY_IMAGE DB_PASSWORD JWT_SECRET; do
    [ -n "${!var:-}" ] || die "missing $var"
  done

  export IMAGE_TAG="$tag"
  compose=(docker compose -p "$COMPOSE_PROJECT" -f docker-compose.yml)
  "${compose[@]}" config -q
  if [ "$check" = true ]; then
    echo "Deploy config OK: env=$env tag=$tag project=$COMPOSE_PROJECT"
    return 0
  fi

  require_release_branch

  if [ -n "${REGISTRY_USER:-}" ] && [ -n "${REGISTRY_TOKEN:-}" ]; then
    printf '%s' "$REGISTRY_TOKEN" | docker login "${REGISTRY_IMAGE%%/*}" --username "$REGISTRY_USER" --password-stdin
  fi
  "${compose[@]}" pull
  "${compose[@]}" up -d --no-build --remove-orphans
  set_conf_tag "$conf" "$tag"
  "${compose[@]}" ps
  echo "Deployed $env with $tag (project $COMPOSE_PROJECT)"
}

main() {
  local command="${1:-}"
  [ $# -eq 0 ] || shift
  case "$command" in
    bump) cmd_bump "$@" ;;
    release) cmd_release "$@" ;;
    check) cmd_check "$@" ;;
    deploy) cmd_deploy "$@" ;;
    -h|--help|"") usage ;;
    *) usage; exit 1 ;;
  esac
}

main "$@"
