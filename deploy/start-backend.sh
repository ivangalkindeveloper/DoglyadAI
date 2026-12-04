#!/usr/bin/env bash
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ROLE="${1:?Expected main or inference}"
COMPOSE=(docker compose)
case "$ROLE" in
main) ;;
inference) COMPOSE+=(--env-file "$REPO_ROOT/backend/inference/secrets/.env") ;;
*) echo "Expected main or inference" >&2; exit 1 ;;
esac
COMPOSE+=(-f "$REPO_ROOT/backend/$ROLE/docker-compose.yml")
SERVICE="backend_$ROLE"

if [[ "$ROLE" == inference ]]; then
    bind_ip="$("${COMPOSE[@]}" config --format json | python3 -c '
import json, sys
port, = json.load(sys.stdin)["services"]["backend_inference"]["ports"]
print(port["host_ip"])
')"
    if [[ "$bind_ip" != 127.0.0.1 && "$bind_ip" != "$(tailscale ip -4)" ]]; then
        echo "Bind inference to loopback or this GPU host's Tailscale IPv4 address" >&2
        exit 1
    fi
fi

mkdir -p "$REPO_ROOT/backend/$ROLE/logs"
"${COMPOSE[@]}" build "$SERVICE"
"${COMPOSE[@]}" run --rm --no-deps --user 0:0 \
    --volume "$REPO_ROOT/backend/$ROLE/secrets:/storage/secrets:rw" \
    --volume "$REPO_ROOT/backend/$ROLE/logs:/storage/logs:rw" \
    --entrypoint python "$SERVICE" - < "$REPO_ROOT/deploy/prepare_backend_storage.py"
"${COMPOSE[@]}" up -d
