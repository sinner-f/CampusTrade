#!/usr/bin/env sh
set -eu

ROOT_DIR="$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"
PID_FILE="$ROOT_DIR/logs/pids.txt"

if [ ! -f "$PID_FILE" ]; then
  echo "No logs/pids.txt found."
  exit 0
fi

while read -r pid name; do
  [ -n "${pid:-}" ] || continue
  echo "stopping ${name:-process} pid=$pid"
  kill "$pid" 2>/dev/null || true
done < "$PID_FILE"

rm -f "$PID_FILE"
echo "Stopped services recorded in logs/pids.txt."
