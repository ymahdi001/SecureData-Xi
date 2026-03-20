#!/bin/bash
# Backup MongoDB and store in backup/

set -e

BACKUP_DIR="$(dirname "$0")/../backup"
TIMESTAMP=$(date +"%Y-%m-%d_%H-%M-%S")


# Option: --db <database_name> | --restore <backup_path>
DB_NAME=""
RESTORE_MODE="false"
RESTORE_PATH=""

while [[ $# -gt 0 ]]; do
  case $1 in
    --db)
      DB_NAME="$2"
      shift 2
      ;;
    --restore)
      RESTORE_MODE="true"
      if [[ -n "$2" && ! "$2" =~ ^- ]]; then
        RESTORE_PATH="$2"
        shift 2
      else
        RESTORE_PATH=""
        shift 1
      fi
      ;;
    *)
      shift
      ;;
  esac
done

if [[ "$RESTORE_MODE" == "true" ]]; then
  if [ -z "$RESTORE_PATH" ] || [ ! -d "$RESTORE_PATH" ]; then
    # If not a directory or not given, try to find the latest backup
    RESTORE_PATH=$(ls -d "$BACKUP_DIR"/mongodb_backup_* 2>/dev/null | tail -1)
    if [ -z "$RESTORE_PATH" ]; then
      echo "No backup found to restore."
      exit 1
    fi
    echo "No path given or not a directory, restoring latest backup: $RESTORE_PATH"
  fi
  echo "Restoring MongoDB from $RESTORE_PATH"
  mongorestore --drop --dir "$RESTORE_PATH"
  if [ $? -eq 0 ]; then
    echo "Restore successful from $RESTORE_PATH"
  else
    echo "Restore failed!"
    exit 1
  fi
  exit 0
fi

if [ -z "$DB_NAME" ]; then
  YML_PATH1="$(dirname "$0")/../application.yml"
  YML_PATH2="$(dirname "$0")/../backend/src/main/resources/application.yml"
  if [ -f "$YML_PATH1" ]; then
    URI_LINE=$(grep 'uri:' "$YML_PATH1" | head -n1)
  elif [ -f "$YML_PATH2" ]; then
    URI_LINE=$(grep 'uri:' "$YML_PATH2" | head -n1)
  else
    URI_LINE=""
  fi
  if [ -n "$URI_LINE" ]; then
    URI=$(echo "$URI_LINE" | awk '{print $2}')
    DB_NAME=$(echo "$URI" | sed -E 's|mongodb://[^/]+/([^?]+).*|\1|')
  fi
fi

# Create backup directory if it doesn't exist
mkdir -p "$BACKUP_DIR"

if [ -n "$DB_NAME" ]; then
  DUMP_PATH="$BACKUP_DIR/mongodb_backup_${DB_NAME}_$TIMESTAMP"
  mongodump --db "$DB_NAME" --out "$DUMP_PATH"
else
  DUMP_PATH="$BACKUP_DIR/mongodb_backup_$TIMESTAMP"
  mongodump --out "$DUMP_PATH"
fi

if [ $? -eq 0 ]; then
  echo "Backup successful: $DUMP_PATH"
else
  echo "Backup failed!"
  exit 1
fi
