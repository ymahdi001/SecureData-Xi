#!/usr/bin/env bash

set -euo pipefail

ARCHIVE_PATH=""
INSTALL_DIR="/opt/pd2s-xi"
PROJECT_NAME="pd2s_xi"
RUNTIME_MODE="auto"
REINSTALL="false"
SKIP_START="false"

usage() {
  cat <<'EOF'
Usage:
  install_xi_from_archive.sh --archive <path> [options]

Required:
  --archive <path>      Path to a .zip or .tar(.gz/.tgz/.bz2/.xz) archive containing Xi files.

Options:
  --install-dir <path>  Target installation directory (default: /opt/pd2s-xi)
  --project-name <name> Docker Compose project name (default: pd2s_xi)
  --runtime <mode>      Runtime mode: auto | compose | jar (default: auto)
  --reinstall           Replace an existing install directory content
  --skip-start          Do not start/restart Xi after extraction
  -h, --help            Show this help

What this script does:
  1) Verifies required tools
  2) Extracts the archive in a temporary directory
  3) Detects install type (compose or jar)
  4) Installs files into the target directory
  5) For compose mode, ensures COMPOSE_PROJECT_NAME is stable
  6) Starts Xi (unless --skip-start)
EOF
}

log() {
  printf '[Xi installer] %s\n' "$1"
}

fail() {
  printf '[Xi installer] ERROR: %s\n' "$1" >&2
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

extract_archive() {
  local archive="$1"
  local output_dir="$2"

  case "$archive" in
    *.zip)
      command_exists unzip || fail "unzip is required to extract .zip archives."
      unzip -q "$archive" -d "$output_dir"
      ;;
    *.tar|*.tar.gz|*.tgz|*.tar.bz2|*.tar.xz)
      tar -xf "$archive" -C "$output_dir"
      ;;
    *)
      fail "Unsupported archive format: $archive"
      ;;
  esac
}

stop_existing_jar_process() {
  local install_dir="$1"
  local pid_file="$install_dir/run/xi-backend.pid"

  if [[ ! -f "$pid_file" ]]; then
    return
  fi

  local pid
  pid="$(cat "$pid_file" 2>/dev/null || true)"

  if [[ -n "$pid" ]] && kill -0 "$pid" >/dev/null 2>&1; then
    log "Stopping previous Xi jar process (PID: $pid)"
    kill "$pid"
  fi
}

start_with_jar() {
  local install_dir="$1"
  local jar_path="$2"

  command_exists java || fail "java is required for jar runtime mode."

  mkdir -p "$install_dir/logs" "$install_dir/run"

  local jar_name
  jar_name="$(basename "$jar_path")"

  log "Starting Xi backend jar"
  (
    cd "$install_dir"
    nohup java -jar "$jar_name" --spring.config.location=file:./application.yml >"$install_dir/logs/xi-backend.out" 2>&1 &
    echo $! >"$install_dir/run/xi-backend.pid"
  )

  log "Xi backend started in jar mode (PID: $(cat "$install_dir/run/xi-backend.pid"))."
  log "Backend URL: http://localhost:8080"
}

detect_install_type() {
  local extract_dir="$1"
  local mode="$2"
  local compose_file=""
  local jar_file=""

  compose_file="$(find "$extract_dir" -type f -name 'docker-compose.xi.yml' | head -n 1)"
  jar_file="$(find "$extract_dir" -type f -name 'backend-*.jar' | head -n 1)"

  case "$mode" in
    compose)
      [[ -n "$compose_file" ]] || fail "--runtime compose requested but docker-compose.xi.yml not found in archive."
      printf 'compose|%s\n' "$compose_file"
      ;;
    jar)
      [[ -n "$jar_file" ]] || fail "--runtime jar requested but backend-*.jar not found in archive."
      printf 'jar|%s\n' "$jar_file"
      ;;
    auto)
      if [[ -n "$compose_file" ]]; then
        printf 'compose|%s\n' "$compose_file"
      elif [[ -n "$jar_file" ]]; then
        printf 'jar|%s\n' "$jar_file"
      else
        fail "No supported Xi runtime files found (docker-compose.xi.yml or backend-*.jar)."
      fi
      ;;
    *)
      fail "Invalid --runtime value: $mode. Expected auto, compose, or jar."
      ;;
  esac
}

ensure_project_name_env() {
  local env_file="$1/.env"
  local project_name="$2"

  if [[ ! -f "$env_file" ]]; then
    printf 'COMPOSE_PROJECT_NAME=%s\n' "$project_name" >"$env_file"
    return
  fi

  if grep -q '^COMPOSE_PROJECT_NAME=' "$env_file"; then
    sed -i "s/^COMPOSE_PROJECT_NAME=.*/COMPOSE_PROJECT_NAME=${project_name}/" "$env_file"
  else
    printf '\nCOMPOSE_PROJECT_NAME=%s\n' "$project_name" >>"$env_file"
  fi
}

parse_args() {
  while [[ $# -gt 0 ]]; do
    case "$1" in
      --archive)
        ARCHIVE_PATH="${2:-}"
        shift 2
        ;;
      --install-dir)
        INSTALL_DIR="${2:-}"
        shift 2
        ;;
      --project-name)
        PROJECT_NAME="${2:-}"
        shift 2
        ;;
      --runtime)
        RUNTIME_MODE="${2:-}"
        shift 2
        ;;
      --reinstall)
        REINSTALL="true"
        shift
        ;;
      --skip-start)
        SKIP_START="true"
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

  [[ -n "$ARCHIVE_PATH" ]] || fail "--archive is required."
  [[ -f "$ARCHIVE_PATH" ]] || fail "Archive not found: $ARCHIVE_PATH"
  [[ -n "$INSTALL_DIR" ]] || fail "--install-dir cannot be empty."
  [[ -n "$PROJECT_NAME" ]] || fail "--project-name cannot be empty."
  [[ -n "$RUNTIME_MODE" ]] || fail "--runtime cannot be empty."
}

main() {
  parse_args "$@"

  local temp_extract
  temp_extract="$(mktemp -d)"
  trap 'rm -rf "${work_dir:-}"' EXIT

  log "Extracting archive: $ARCHIVE_PATH"
  extract_archive "$ARCHIVE_PATH" "$temp_extract"

  local detected
  detected="$(detect_install_type "$temp_extract" "$RUNTIME_MODE")"

  local install_type
  install_type="${detected%%|*}"

  local runtime_file
  runtime_file="${detected#*|}"

  local source_dir
  source_dir="$(dirname "$runtime_file")"

  local jar_file=""
  if [[ "$install_type" == "jar" ]]; then
    jar_file="$runtime_file"
  fi

  mkdir -p "$INSTALL_DIR"

  if [[ -n "$(find "$INSTALL_DIR" -mindepth 1 -maxdepth 1 -print -quit)" ]]; then
    if [[ "$REINSTALL" == "true" ]]; then
      stop_existing_jar_process "$INSTALL_DIR"
      log "Replacing existing installation in: $INSTALL_DIR"
      find "$INSTALL_DIR" -mindepth 1 -maxdepth 1 -exec rm -rf {} +
    else
      fail "Install directory is not empty. Re-run with --reinstall to replace files."
    fi
  fi

  log "Copying files to: $INSTALL_DIR"
  cp -a "$source_dir"/. "$INSTALL_DIR"/

  if [[ "$install_type" == "compose" ]]; then
    ensure_project_name_env "$INSTALL_DIR" "$PROJECT_NAME"
  fi

  if [[ "$SKIP_START" == "true" ]]; then
    log "Installation complete. Xi start skipped by option."
    exit 0
  fi

  if [[ "$install_type" == "compose" ]]; then
    command_exists docker || fail "docker is required for compose runtime mode."
    docker info >/dev/null 2>&1 || fail "docker is not running or current user has no access."

    local compose
    compose="$(compose_cmd)"

    log "Starting Xi stack with Docker Compose"
    (
      cd "$INSTALL_DIR"
      $compose -f docker-compose.xi.yml pull
      $compose -f docker-compose.xi.yml up -d
    )

    log "Xi installation completed successfully (compose mode)."
    log "Access frontend on http://localhost:5174 and backend on http://localhost:8081"
  else
    local installed_jar
    installed_jar="$INSTALL_DIR/$(basename "$jar_file")"
    [[ -f "$installed_jar" ]] || fail "Installed backend jar was not found: $installed_jar"

    start_with_jar "$INSTALL_DIR" "$installed_jar"
    log "Xi installation completed successfully (jar mode)."
  fi
}

main "$@"
