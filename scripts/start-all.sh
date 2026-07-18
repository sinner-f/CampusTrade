#!/usr/bin/env sh
set -eu

# Records process ids in logs/pids.txt and writes one log per service.
ROOT_DIR="$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"
LOG_DIR="$ROOT_DIR/logs"
PID_FILE="$LOG_DIR/pids.txt"
ENV_FILE="$ROOT_DIR/.env"

mkdir -p "$LOG_DIR"
: > "$PID_FILE"

require_command() {
  command -v "$1" >/dev/null 2>&1 || {
    echo "Missing command: $1" >&2
    exit 1
  }
}

load_env() {
  [ -f "$ENV_FILE" ] || return 0
  set -a
  # shellcheck disable=SC1090
  . "$ENV_FILE"
  set +a
}

start_process() {
  name="$1"
  workdir="$2"
  shift 2
  log="$LOG_DIR/$name.log"
  (
    cd "$workdir"
    "$@"
  ) >"$log" 2>&1 &
  pid="$!"
  printf '%s %s\n' "$pid" "$name" >> "$PID_FILE"
  echo "started $name pid=$pid log=$log"
}

require_command java
require_command mvn
require_command node
require_command pnpm
if [ "${SKIP_INFRA:-false}" != "true" ]; then
  require_command docker
fi
if command -v mysql >/dev/null 2>&1; then
  echo "mysql client found"
else
  echo "mysql client not found; docker compose MySQL will still be started when available"
fi

load_env
export MYSQL_HOST="${MYSQL_HOST:-127.0.0.1}"
export MYSQL_PORT="${MYSQL_PORT:-3306}"
export MYSQL_DATABASE="${MYSQL_DATABASE:-campus_secondhand}"
export MYSQL_USER="${MYSQL_USER:-root}"
export MYSQL_USERNAME="${MYSQL_USERNAME:-$MYSQL_USER}"
export JWT_SECRET="${JWT_SECRET:-campus-demo-jwt-secret-change-before-real-use-2026}"
export INTERNAL_TOKEN="${INTERNAL_TOKEN:-campus-demo-internal-token-change-before-real-use-2026}"
export UPLOAD_ROOT="${UPLOAD_ROOT:-$ROOT_DIR/uploads}"
export AI_FAKE_MODE="${AI_FAKE_MODE:-true}"

if [ "${SKIP_INFRA:-false}" != "true" ]; then
  (cd "$ROOT_DIR" && docker compose up -d mysql redis)
fi

BACKEND_DIR="$ROOT_DIR/backend"
for service in auth-service user-service product-service file-service ai-service message-service favorite-service report-service admin-service api-gateway; do
  start_process "$service" "$BACKEND_DIR" mvn -pl "$service" spring-boot:run -Dspring-boot.run.profiles=dev
  sleep 3
done

if [ "${SKIP_FRONTEND:-false}" != "true" ]; then
  start_process frontend "$ROOT_DIR/frontend" pnpm dev
fi

echo "All requested services started. PID file: $PID_FILE"
