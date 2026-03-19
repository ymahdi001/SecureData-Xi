#!/usr/bin/env bash

set -euo pipefail

INSTALL_DIR="/opt/pd2s-xi"
OUTPUT_PATH=""
RUNTIME_MODE="auto"
MONGO_URI=""
DB_NAME=""

usage() {
  cat <<'EOF'
Usage:
  backup_xi_state.sh [options]

Options:
  --install-dir <path>  Xi install directory (default: /opt/pd2s-xi)
  --output <path>       Output backup archive (.tar.gz). Default: ./xi-backup-<timestamp>.tar.gz
  --runtime <mode>      Runtime mode: auto | compose | local (default: auto)
  --mongo-uri <uri>     Mongo URI for local mode (default from application.yml, fallback mongodb://localhost:27017/pd2s)
  --db-name <name>      Mongo DB name for local mode (optional)
  -h, --help            Show this help

Backup content:
  - MongoDB dump (archive.gz)
  - Config files (application.yml, hash-index-config.properties, .env, docker-compose.xi.yml when present)
  - Metadata (timestamp, mode, db info)
EOF
}

log() {
  printf '[Xi backup] %s\n' "$1"
}

fail() {
  printf '[Xi backup] ERROR: %s\n' "$1" >&2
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

value_after_last_slash() {
  local text="$1"
  text="${text%%\?*}"
  text="${text%%/*}/$(printf '%s' "${text#*/}" | sed 's@^/*@@')"
  printf '%s' "${text##*/}"
}

extract_db_from_uri() {
  local uri="$1"
  local db

  db="$(printf '%s' "$uri" | sed -E 's#^[^/]+//##; s#^[^/]*/##; s#\?.*$##')"
  if [[ -z "$db" || "$db" == "$uri" ]]; then
    printf ''
    return
  fi

  printf '%s' "${db##*/}"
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
      --output)
        OUTPUT_PATH="${2:-}"
        shift 2
        ;;
      --runtime)
        RUNTIME_MODE="${2:-}"
        shift 2
        ;;
      --mongo-uri)
        MONGO_URI="${2:-}"
        shift 2
        ;;
      --db-name)
        DB_NAME="${2:-}"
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
  [[ -d "$INSTALL_DIR" ]] || fail "Install directory not found: $INSTALL_DIR"

  if [[ -z "$OUTPUT_PATH" ]]; then
    OUTPUT_PATH="$PWD/xi-backup-$(date +%Y%m%d-%H%M%S).tar.gz"
  fi

  [[ "$RUNTIME_MODE" == "auto" || "$RUNTIME_MODE" == "compose" || "$RUNTIME_MODE" == "local" ]] || fail "Invalid --runtime value: $RUNTIME_MODE"
}

copy_configs() {
  local cfg_dir="$1"

  mkdir -p "$cfg_dir"

  local files
  files=(
    "application.yml"
    "hash-index-config.properties"
    ".env"
    "docker-compose.xi.yml"
  )

  local copied="false"
  local file
  for file in "${files[@]}"; do
    if [[ -f "$INSTALL_DIR/$file" ]]; then
      cp -a "$INSTALL_DIR/$file" "$cfg_dir/$file"
      copied="true"
    fi
  done

  if [[ "$copied" == "false" ]]; then
    log "No known config files found in install directory."
  fi
}

backup_with_compose() {
  local work_dir="$1"
  local dump_file="$work_dir/mongo/archive.gz"

  command_exists docker || fail "docker is required for compose runtime mode."
  docker info >/dev/null 2>&1 || fail "docker is not running or current user has no access."

  local compose
  compose="$(compose_cmd)"

  [[ -f "$INSTALL_DIR/docker-compose.xi.yml" ]] || fail "docker-compose.xi.yml not found in $INSTALL_DIR"

  log "Creating MongoDB dump through Docker Compose service 'mongo'"
  (
    cd "$INSTALL_DIR"
    $compose -f docker-compose.xi.yml exec -T mongo mongodump --archive --gzip
  ) >"$dump_file"
}

backup_with_local_tools() {
  local work_dir="$1"
  local dump_file="$work_dir/mongo/archive.gz"

  command_exists mongodump || fail "mongodump is required for local runtime mode."

  local uri
  uri="$MONGO_URI"
  if [[ -z "$uri" ]]; then
    uri="$(detect_local_mongo_uri)"
  fi

  local db
  db="$DB_NAME"
  if [[ -z "$db" ]]; then
    db="$(extract_db_from_uri "$uri")"
  fi

  if [[ -n "$db" ]]; then
    log "Creating local MongoDB dump for database: $db"
    mongodump --uri "$uri" --db "$db" --archive="$dump_file" --gzip
  else
    log "Creating local MongoDB dump for all databases"
    mongodump --uri "$uri" --archive="$dump_file" --gzip
  fi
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

main() {
  parse_args "$@"

  local work_dir
  work_dir="$(mktemp -d)"
  trap 'rm -rf "${work_dir:-}"' EXIT

  mkdir -p "$work_dir/mongo" "$work_dir/config"

  local mode
  mode="$(detect_mode)"

  if [[ "$mode" == "compose" ]]; then
    backup_with_compose "$work_dir"
  else
    backup_with_local_tools "$work_dir"
  fi

  copy_configs "$work_dir/config"

  local now
  now="$(date -u +%Y-%m-%dT%H:%M:%SZ)"
  {
    printf 'created_at_utc=%s\n' "$now"
    printf 'runtime_mode=%s\n' "$mode"
    printf 'install_dir=%s\n' "$INSTALL_DIR"
    printf 'mongo_uri_hint=%s\n' "${MONGO_URI:-$(detect_local_mongo_uri)}"
    printf 'db_name_hint=%s\n' "${DB_NAME:-}"
  } >"$work_dir/metadata.env"

  mkdir -p "$(dirname "$OUTPUT_PATH")"
  tar -czf "$OUTPUT_PATH" -C "$work_dir" .

  log "Backup created: $OUTPUT_PATH"
}

main "$@"
