# Performance Tests Guide

This document explains how to run the Gatling performance tests for the XI backend, generate reports, and perform a quick memory stability check.

## 1) Prerequisites

- Docker + Docker Compose
- Java 21
- Maven available in PATH
- Backend stack available from project root

Example project root :

```bash
/home/<user>/projet
```

## 2) Start Services

From project root:

```bash
cd /home/<user>/projet
docker compose -f docker-compose.xi.yml up -d mongo xi-node
docker compose -f docker-compose.xi.yml ps
```

Expected:
- `pd2s-xi-backend-standalone` is `Up`
- `pd2s-xi-mongo` is `Up (healthy)`

Optional quick API check:

```bash
curl -s -X POST "http://localhost:8081/api/fetch" \
  -H "Content-Type: application/json" \
  -d '{"tag":"perf"}'
```

## 3) Run Injection Scenario

From `performance-tests`:

```bash
cd /home/<user>/projet/performance-tests
mvn gatling:test "-Dgatling.simulationClass=fr.univ.pd2s.performance.scenarios.DataInjectionSimulation" "-DTARGET_URL=http://localhost:8081"
```

## 4) Run Concurrent Search Scenario

From `performance-tests`:

```bash
mvn gatling:test "-Dgatling.simulationClass=fr.univ.pd2s.performance.scenarios.ConcurrentSearchSimulation" "-DTARGET_URL=http://localhost:8081"
```

## 5) Open Gatling Reports

Reports are generated in:

```text
performance-tests/target/gatling/
```

Folders are timestamped. Open the latest `index.html` inside each simulation folder.

Typical folder names:
- `datainjectionsimulation-<timestamp>`
- `concurrentsearchsimulation-<timestamp>`

## 6) Adjust Load Profiles

Edit scenario files:
- `src/test/java/fr/univ/pd2s/performance/scenarios/DataInjectionSimulation.java`
- `src/test/java/fr/univ/pd2s/performance/scenarios/ConcurrentSearchSimulation.java`

Main variables to adjust:

- `rampUsers(n).during(t)`
  Gradually injects `n` virtual users over `t` seconds.
  Example: `rampUsers(10).during(15)` means 10 users are added progressively during 15 seconds.

- `constantUsersPerSec(r).during(t)`
  Injects users at a constant rate `r` (users/second) for `t` seconds.
  Example: `constantUsersPerSec(25).during(20)` means 25 new users per second during 20 seconds.

- `repeat(k).on(...)`
  Repeats the request chain `k` times for each virtual user.
  Increasing `k` increases total requests per user.

- `pause(min, max)`
  Adds a random wait between requests, between `min` and `max`.
  Lower pause values increase pressure on the backend.

- `atOnceUsers(n)`
  Starts `n` users immediately at test start.
  Useful to create an initial burst.

- `maxDuration(t)`
  Hard stop for the whole simulation after `t` seconds, even if some users are still active.
  Useful for deterministic run duration in CI/local execution.

How to read a profile:

- Injection/open model (`atOnceUsers`, `rampUsers`, `constantUsersPerSec`) controls how fast users arrive.
- User behavior (`repeat`, `pause`) controls what each user does after arrival.
- Global cap (`maxDuration`) controls total wall-clock test time.

Quick tuning guidance:

- Increase load with `constantUsersPerSec` first.
- Increase traffic density with higher `repeat` and lower `pause`.
- Keep `maxDuration` explicit to make runs reproducible.

## 7) Quick Memory Stability Check (Short Window)

This script runs concurrent search while sampling backend memory every 5s.
It is path-agnostic: run it from inside `performance-tests`.

```bash
#!/usr/bin/env bash
set -euo pipefail

# Optional overrides:
# CONTAINER_NAME=pd2s-xi-backend-standalone TARGET_URL=http://localhost:8081 SAMPLES=24 INTERVAL=5 ./memory_check.sh

CONTAINER_NAME="${CONTAINER_NAME:-pd2s-xi-backend-standalone}"
TARGET_URL="${TARGET_URL:-http://localhost:8081}"
SAMPLES="${SAMPLES:-20}"
INTERVAL="${INTERVAL:-5}"

if [[ ! -f "pom.xml" ]]; then
  echo "Run this script from the performance-tests directory (where pom.xml exists)."
  exit 1
fi

if ! docker ps --format '{{.Names}}' | grep -Fxq "$CONTAINER_NAME"; then
  echo "Container '$CONTAINER_NAME' is not running. Start services first."
  exit 1
fi

mvn -q gatling:test "-Dgatling.simulationClass=fr.univ.pd2s.performance.scenarios.ConcurrentSearchSimulation" "-DTARGET_URL=${TARGET_URL}" &
LOAD_PID=$!
trap 'kill "$LOAD_PID" >/dev/null 2>&1 || true' EXIT

sleep "$INTERVAL"

first=""
last=""
min=""
max=""

for i in $(seq 1 "$SAMPLES"); do
  used_raw=$(docker stats --no-stream --format "{{.MemUsage}}" "$CONTAINER_NAME" | awk -F'/' '{print $1}' | xargs)
  used_mib=$(echo "$used_raw" | sed -E 's/([0-9.]+)MiB/\1/;s/([0-9.]+)GiB/\1*1024/' | bc -l)

  if [[ -z "$first" ]]; then first="$used_mib"; fi
  last="$used_mib"
  if [[ -z "$min" ]] || awk "BEGIN {exit !($used_mib < $min)}"; then min="$used_mib"; fi
  if [[ -z "$max" ]] || awk "BEGIN {exit !($used_mib > $max)}"; then max="$used_mib"; fi

  printf "%s used=%s (%.2f MiB)\n" "$(date +%H:%M:%S)" "$used_raw" "$used_mib"
  sleep "$INTERVAL"
done

wait "$LOAD_PID" || true
trap - EXIT

delta=$(awk "BEGIN {printf \"%.2f\", ($last - $first)}")
printf "FIRST_MiB=%.2f LAST_MiB=%.2f MIN_MiB=%.2f MAX_MiB=%.2f DELTA_MiB=%s\n" "$first" "$last" "$min" "$max" "$delta"
```

Quick use:

```bash
cd /path/to/projet/performance-tests
bash memory_check.sh
```

Interpretation:
- If memory oscillates in a bounded range with small end delta, no short-term leak signal.
- For strong leak validation, run endurance (30-60+ minutes) with JVM heap/GC monitoring.

## 8) Troubleshooting

### Connection refused

- Ensure services are up:

```bash
docker compose -f docker-compose.xi.yml ps
```

- Ensure target URL is passed as JVM property:

```bash
"-DTARGET_URL=http://localhost:8081"
```

### Clean test artifacts

```bash
mvn clean
```
