#!/usr/bin/env bash

set -euo pipefail

INSTALL_DIR="/opt/pd2s-xi"
RUNTIME_MODE="auto"
BASE_URL=""
MONGO_URI=""

usage() {
  cat <<'EOF'
Usage:
  verify_xi_after_reinstall.sh [options]

Options:
  --install-dir <path>  Xi install directory (default: /opt/pd2s-xi)
  --runtime <mode>      Runtime mode: auto | compose | local (default: auto)
  --base-url <url>      Backend base URL (default: auto-detect localhost:8081 then :8080)
  --mongo-uri <uri>     Mongo URI for local mode (default from application.yml, fallback mongodb://localhost:27017/pd2s)
  -h, --help            Show this help

Checks performed:
  1) Backend HTTP is reachable after reinstall
  2) Xi API endpoint responds on /api/fetch
  3) MongoDB ping works (compose service or local mongosh)
EOF
}

log() {
  printf '[Xi verify] %s\n' "$1"
}

fail() {
  printf '[Xi verify] ERROR: %s\n' "$1" >&2
  exit 1
}

command_exists() {
  command -v "$1" >/dev/null 2>&1
}

compose_cmd() {
  if docker compose version >/dev/null 2>&1; then
    echo "docker compose"
    return
  fi

  if command_exists docker-compose; then
    echo "docker-compose"
    return
  fi

  fail "Docker Compose is required but was not found."
}

detect_local_mongo_uri() {
  local app_file="$INSTALL_DIR/application.yml"
  local uri=""

  if [[ -f "$app_file" ]]; then
    uri="$(grep -E '^[[:space:]]*uri:[[:space:]]*' "$app_file" | head -n 1 | sed -E 's/^[[:space:]]*uri:[[:space:]]*//')"
  fi

  if [[ -z "$uri" ]]; then
    uri="mongodb://localhost:27017/pd2s"
  fi

  printf '%s' "$uri"
}

parse_args() {
  while [[ $# -gt 0 ]]; do
    case "$1" in
      --install-dir)
        INSTALL_DIR="${2:-}"
        shift 2
        ;;
      --runtime)
        RUNTIME_MODE="${2:-}"
        shift 2
        ;;
      --base-url)
        BASE_URL="${2:-}"
        shift 2
        ;;
      --mongo-uri)
        MONGO_URI="${2:-}"
        shift 2
        ;;
      -h|--help)
        usage
        exit 0
        ;;
      *)
        fail "Unknown argument: $1"
        ;;
    esac
  done

  [[ -n "$INSTALL_DIR" ]] || fail "--install-dir cannot be empty."
  [[ "$RUNTIME_MODE" == "auto" || "$RUNTIME_MODE" == "compose" || "$RUNTIME_MODE" == "local" ]] || fail "Invalid --runtime value: $RUNTIME_MODE"
}

detect_mode() {
  if [[ "$RUNTIME_MODE" != "auto" ]]; then
    printf '%s' "$RUNTIME_MODE"
    return
  fi

  if [[ -f "$INSTALL_DIR/docker-compose.xi.yml" ]]; then
    printf 'compose'
  else
    printf 'local'
  fi
}

http_status() {
  local url="$1"
  curl -sS -o /tmp/xi-verify-body.txt -w '%{http_code}' \
    -X POST \
    -H 'Content-Type: application/json' \
    -d '{}' \
    "$url/api/fetch"
}

detect_backend_url() {
  local candidates
  if [[ -n "$BASE_URL" ]]; then
    candidates="$BASE_URL"
  else
    candidates="http://localhost:8081 http://localhost:8080"
  fi

  local c
  for c in $candidates; do
    local code
    code="$(http_status "$c" || true)"

    # /api/fetch with empty map commonly returns 400 when service is alive.
    if [[ "$code" == "200" || "$code" == "400" || "$code" == "401" || "$code" == "403" ]]; then
      printf '%s' "$c"
      return
    fi
  done

  fail "Could not reach Xi backend on /api/fetch. Tried: $candidates"
}

verify_backend() {
  local url="$1"
  local code
  code="$(http_status "$url")"

  case "$code" in
    200|400|401|403)
      log "Backend check OK at $url (HTTP $code on POST /api/fetch)"
      ;;
    *)
      fail "Backend check failed at $url (HTTP $code on POST /api/fetch)"
      ;;
  esac
}

verify_mongo_compose() {
  command_exists docker || fail "docker is required for compose runtime mode."
  docker info >/dev/null 2>&1 || fail "docker is not running or current user has no access."

  local compose
  compose="$(compose_cmd)"

  [[ -f "$INSTALL_DIR/docker-compose.xi.yml" ]] || fail "docker-compose.xi.yml not found in $INSTALL_DIR"

  local ping
  ping="$(cd "$INSTALL_DIR" && $compose -f docker-compose.xi.yml exec -T mongo mongosh --quiet --eval 'db.adminCommand({ ping: 1 }).ok' | tr -d '\r' | tail -n 1)"

  [[ "$ping" == "1" || "$ping" == "1.0" ]] || fail "Mongo compose ping failed (got: $ping)"
  log "MongoDB check OK through compose service 'mongo'"
}

verify_mongo_local() {
  command_exists mongosh || fail "mongosh is required for local runtime mode."

  local uri
  uri="$MONGO_URI"
  if [[ -z "$uri" ]]; then
    uri="$(detect_local_mongo_uri)"
  fi

  local ping
  ping="$(mongosh "$uri" --quiet --eval 'db.adminCommand({ ping: 1 }).ok' | tr -d '\r' | tail -n 1)"

  [[ "$ping" == "1" || "$ping" == "1.0" ]] || fail "Mongo local ping failed for URI: $uri"
  log "MongoDB check OK on $uri"
}

main() {
  parse_args "$@"

  command_exists curl || fail "curl is required."

  local mode
  mode="$(detect_mode)"

  local backend_url
  backend_url="$(detect_backend_url)"
  verify_backend "$backend_url"

  if [[ "$mode" == "compose" ]]; then
    verify_mongo_compose
  else
    verify_mongo_local
  fi

  log "Xi verification PASSED after reinstall."
}

main "$@"
