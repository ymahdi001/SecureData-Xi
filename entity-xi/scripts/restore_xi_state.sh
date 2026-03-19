#!/usr/bin/env bash

set -euo pipefail

BACKUP_PATH=""
INSTALL_DIR="/opt/pd2s-xi"
RUNTIME_MODE="auto"
MONGO_URI=""
DB_NAME=""
SKIP_CONFIG="false"
SKIP_DB="false"

usage() {
  cat <<'EOF'
Usage:
  restore_xi_state.sh --backup <path> [options]

Required:
  --backup <path>       Backup archive (.tar.gz) created by backup_xi_state.sh

Options:
  --install-dir <path>  Xi install directory (default: /opt/pd2s-xi)
  --runtime <mode>      Runtime mode: auto | compose | local (default: auto)
  --mongo-uri <uri>     Mongo URI for local mode (default from backup metadata, then application.yml, then mongodb://localhost:27017/pd2s)
  --db-name <name>      Mongo DB name for local mode (optional)
  --skip-config         Restore database only
  --skip-db             Restore config only
  -h, --help            Show this help
EOF
}

log() {
  printf '[Xi restore] %s\n' "$1"
}

fail() {
  printf '[Xi restore] ERROR: %s\n' "$1" >&2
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
      --backup)
        BACKUP_PATH="${2:-}"
        shift 2
        ;;
      --install-dir)
        INSTALL_DIR="${2:-}"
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
      --skip-config)
        SKIP_CONFIG="true"
        shift
        ;;
      --skip-db)
        SKIP_DB="true"
        shift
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

  [[ -n "$BACKUP_PATH" ]] || fail "--backup is required."
  [[ -f "$BACKUP_PATH" ]] || fail "Backup file not found: $BACKUP_PATH"
  [[ -n "$INSTALL_DIR" ]] || fail "--install-dir cannot be empty."
  [[ "$RUNTIME_MODE" == "auto" || "$RUNTIME_MODE" == "compose" || "$RUNTIME_MODE" == "local" ]] || fail "Invalid --runtime value: $RUNTIME_MODE"

  if [[ "$SKIP_CONFIG" == "true" && "$SKIP_DB" == "true" ]]; then
    fail "Both --skip-config and --skip-db are set. Nothing to restore."
  fi
}

restore_configs() {
  local extracted="$1"
  local cfg_dir="$extracted/config"

  [[ -d "$cfg_dir" ]] || fail "Backup does not contain config directory."

  mkdir -p "$INSTALL_DIR"

  local files
  files=(
    "application.yml"
    "hash-index-config.properties"
    ".env"
    "docker-compose.xi.yml"
  )

  local restored_any="false"
  local file
  for file in "${files[@]}"; do
    if [[ -f "$cfg_dir/$file" ]]; then
      cp -a "$cfg_dir/$file" "$INSTALL_DIR/$file"
      restored_any="true"
    fi
  done

  if [[ "$restored_any" == "false" ]]; then
    fail "No known config files found in backup config directory."
  fi
}

restore_with_compose() {
  local extracted="$1"
  local dump_file="$extracted/mongo/archive.gz"

  [[ -f "$dump_file" ]] || fail "Mongo dump not found in backup: $dump_file"

  command_exists docker || fail "docker is required for compose runtime mode."
  docker info >/dev/null 2>&1 || fail "docker is not running or current user has no access."

  local compose
  compose="$(compose_cmd)"

  [[ -f "$INSTALL_DIR/docker-compose.xi.yml" ]] || fail "docker-compose.xi.yml not found in $INSTALL_DIR"

  log "Restoring MongoDB dump through Docker Compose service 'mongo'"
  (
    cd "$INSTALL_DIR"
    cat "$dump_file" | $compose -f docker-compose.xi.yml exec -T mongo mongorestore --archive --gzip --drop
  )
}

restore_with_local_tools() {
  local extracted="$1"
  local dump_file="$extracted/mongo/archive.gz"

  [[ -f "$dump_file" ]] || fail "Mongo dump not found in backup: $dump_file"
  command_exists mongorestore || fail "mongorestore is required for local runtime mode."

  local uri
  uri="$MONGO_URI"
  if [[ -z "$uri" ]]; then
    if [[ -f "$extracted/metadata.env" ]]; then
      uri="$(grep -E '^mongo_uri_hint=' "$extracted/metadata.env" | head -n 1 | cut -d'=' -f2- || true)"
    fi
  fi
  if [[ -z "$uri" ]]; then
    uri="$(detect_local_mongo_uri)"
  fi

  local db
  db="$DB_NAME"
  if [[ -z "$db" ]]; then
    db="$(extract_db_from_uri "$uri")"
  fi

  if [[ -n "$db" ]]; then
    log "Restoring local MongoDB dump for database: $db"
    mongorestore --uri "$uri" --db "$db" --archive="$dump_file" --gzip --drop
  else
    log "Restoring local MongoDB dump for all databases"
    mongorestore --uri "$uri" --archive="$dump_file" --gzip --drop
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

  local extracted
  extracted="$(mktemp -d)"
  trap 'rm -rf "${extracted:-}"' EXIT

  tar -xzf "$BACKUP_PATH" -C "$extracted"

  if [[ "$SKIP_CONFIG" != "true" ]]; then
    log "Restoring Xi config files"
    restore_configs "$extracted"
  fi

  if [[ "$SKIP_DB" != "true" ]]; then
    local mode
    mode="$(detect_mode)"

    if [[ "$mode" == "compose" ]]; then
      restore_with_compose "$extracted"
    else
      restore_with_local_tools "$extracted"
    fi
  fi

  log "Restore completed successfully from: $BACKUP_PATH"
}

main "$@"
