#!/bin/bash
# Check if Xi backend is responding and MongoDB is working.
# Usage: ./check_xi_status.sh [--url <url>] [--timeout <seconds>]

APP_YML1="$(dirname "$0")/../backend/src/main/resources/application.yml"
APP_YML2="$(dirname "$0")/../application.yml"
PORT=""
MONGO_URI=""
for YML in "$APP_YML1" "$APP_YML2"; do
  if [ -f "$YML" ]; then
    PORT_LINE=$(grep 'server:' "$YML" -A 2 | grep 'port:' | head -n1)
    if [[ -n "$PORT_LINE" ]]; then
      PORT=$(echo "$PORT_LINE" | grep -oE '[0-9]+')
    fi
    MONGO_LINE=$(grep 'mongodb:' "$YML" -A 2 | grep 'uri:' | head -n1)
    if [[ -n "$MONGO_LINE" ]]; then
      MONGO_URI=$(echo "$MONGO_LINE" | sed -E 's/.*uri: *//')
    fi
    if [[ -n "$PORT" && -n "$MONGO_URI" ]]; then
      break
    fi
  fi
done
if [[ -z "$PORT" ]]; then
  echo "Port not found in application.yml, please specify with --url or check your application.yml for server.port configuration."
  exit 1
fi
if [[ -z "$MONGO_URI" ]]; then
  echo "MongoDB URI not found in application.yml, please check your application.yml for spring.mongodb.uri configuration."
  exit 1
fi

URL="http://localhost:$PORT/"
TIMEOUT=10


while [[ $# -gt 0 ]]; do
  case $1 in
    --url)
      URL="$2"
      shift 2
      ;;
    --timeout)
      TIMEOUT="$2"
      shift 2
      ;;
    *)
      shift
      ;;
  esac
done

echo "Checking Xi status..."
ATTEMPT=0
while [[ $ATTEMPT -lt $TIMEOUT ]]; do
  sleep 1
  if curl -s "$URL" > /dev/null; then
    echo "Xi is working : $URL is accessible."
    break
  fi
  ((ATTEMPT++))
done
if [[ $ATTEMPT -ge $TIMEOUT ]]; then
  echo "Xi do not respond in $URL after $TIMEOUT seconds."
fi

echo "Checking MongoDB connection with URI: $MONGO_URI"
if command -v mongosh &> /dev/null; then
    mongosh "$MONGO_URI" --eval "db.runCommand({ ping: 1 })" --quiet | grep 'ok' > /dev/null
    if [[ $? -eq 0 ]]; then
      echo "MongoDB is working : $MONGO_URI is accessible."
      exit 0
    else
      echo "MongoDB is NOT accessible at $MONGO_URI."
      exit 2
    fi
  elif command -v mongo &> /dev/null; then
    mongo "$MONGO_URI" --eval "db.runCommand({ ping: 1 })" --quiet | grep 'ok' > /dev/null
    if [[ $? -eq 0 ]]; then
      echo "MongoDB is working : $MONGO_URI is accessible."
      exit 0
    else
      echo "MongoDB is NOT accessible at $MONGO_URI."
      exit 2
    fi
  else
    echo "Neither mongosh nor mongo client is installed. Cannot check MongoDB status."
    exit 3
  fi

exit 1
