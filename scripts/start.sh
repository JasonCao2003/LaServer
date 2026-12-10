#!/usr/bin/env bash
set -euo pipefail

BASE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# 支持在仓库根目录或预编译包根目录运行
if [[ -f "$BASE_DIR/../build/laserver-api-0.1.0-SNAPSHOT.jar" ]]; then
  ROOT_DIR="$(cd "$BASE_DIR/.." && pwd)"
else
  ROOT_DIR="$BASE_DIR"
fi

RUN_DIR="$ROOT_DIR/.run"
mkdir -p "$RUN_DIR" "$ROOT_DIR/data/db"

LASERVER_JAR="${LASERVER_JAR:-$ROOT_DIR/build/laserver-api-0.1.0-SNAPSHOT.jar}"
[[ -f "$LASERVER_JAR" ]] || LASERVER_JAR="$ROOT_DIR/laserver-api.jar"

LAROOM_JAR="${LAROOM_JAR:-$ROOT_DIR/laroom/laroom.jar}"
[[ -f "$LAROOM_JAR" ]] || LAROOM_JAR="$ROOT_DIR/../LaRoom/target/laroom-0.1.0-SNAPSHOT.jar"

LAROOM_NATIVE="${LAROOM_NATIVE:-$ROOT_DIR/laroom/native}"
[[ -d "$LAROOM_NATIVE" ]] || LAROOM_NATIVE="$ROOT_DIR/../LaRoom/target/native"

LASERVER_PID="$RUN_DIR/laserver.pid"
LAROOM_PID="$RUN_DIR/laroom.pid"
LASERVER_LOG="$RUN_DIR/laserver.log"
LAROOM_LOG="$RUN_DIR/laroom.log"

SERVER_PORT="${SERVER_PORT:-8443}"
ROOM_HOST="${ROOM_HOST:-0.0.0.0}"
ROOM_PORT="${ROOM_PORT:-25565}"
ROOM_READY_PORT="${ROOM_READY_PORT:-8081}"

detect_ip() {
  if [[ -n "${PUBLIC_HOST:-}" ]]; then
    printf '%s' "$PUBLIC_HOST"
    return
  fi
  local ip=""
  if command -v ip >/dev/null 2>&1; then
    ip="$(ip route get 1.1.1.1 2>/dev/null | awk '{for(i=1;i<=NF;i++) if($i=="src"){print $(i+1); exit}}' || true)"
  fi
  if [[ -z "$ip" ]] && command -v hostname >/dev/null 2>&1; then
    ip="$(hostname -I 2>/dev/null | awk '{print $1}' || true)"
  fi
  printf '%s' "${ip:-127.0.0.1}"
}

sync_room_config_ip() {
  local cfg="$ROOT_DIR/data/config/room_config.json"
  [[ -f "$cfg" ]] || return 0
  local ip
  ip="$(detect_ip)"
  if command -v python3 >/dev/null 2>&1; then
    python3 - "$cfg" "$ip" "$ROOM_PORT" <<'PY'
import json, sys
path, ip, port = sys.argv[1], sys.argv[2], int(sys.argv[3])
with open(path, "r", encoding="utf-8") as f:
    data = json.load(f)
if data.get("ip_host") != ip or data.get("realtime_port") != port:
    data["ip_host"] = ip
    data["realtime_port"] = port
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False)
    print(f"[LaServer] 已自动更新 room_config.json -> {ip}:{port}")
PY
  elif command -v jq >/dev/null 2>&1; then
    local tmp="${cfg}.tmp"
    jq --arg ip "$ip" --argjson port "$ROOM_PORT" '.ip_host=$ip | .realtime_port=$port' "$cfg" > "$tmp" && mv "$tmp" "$cfg"
    echo "[LaServer] 已自动更新 room_config.json -> ${ip}:${ROOM_PORT}"
  fi
}

is_running() {
  local pid_file="$1"
  [[ -f "$pid_file" ]] || return 1
  local pid
  pid="$(cat "$pid_file" 2>/dev/null || true)"
  [[ -n "$pid" ]] && kill -0 "$pid" 2>/dev/null
}

start_all() {
  sync_room_config_ip

  if is_running "$LASERVER_PID"; then
    echo "LaServer 已在运行 (PID $(cat "$LASERVER_PID"))"
  else
    if [[ ! -f "$LASERVER_JAR" ]]; then
      echo "未找到 LaServer JAR: $LASERVER_JAR" >&2
      exit 1
    fi
    SERVER_PORT="$SERVER_PORT" \
    LASERVER_CONFIG_DIR="$ROOT_DIR/data/config" \
    LASERVER_SSL_CERT="file:$ROOT_DIR/data/ssl/server.crt" \
    LASERVER_SSL_KEY="file:$ROOT_DIR/data/ssl/server.key" \
    LASERVER_AUTO_AUTH_ENABLED="${LASERVER_AUTO_AUTH_ENABLED:-true}" \
    nohup java -jar "$LASERVER_JAR" >"$LASERVER_LOG" 2>&1 &
    echo $! >"$LASERVER_PID"
    echo "LaServer 已启动 (PID $(cat "$LASERVER_PID"), HTTPS :$SERVER_PORT, 免MySQL模式)"
  fi

  if [[ -f "$LAROOM_JAR" && -f "$LAROOM_NATIVE/liblaroom_skyenet.so" ]]; then
    if is_running "$LAROOM_PID"; then
      echo "LaRoom 已在运行 (PID $(cat "$LAROOM_PID"))"
    else
      ROOM_HOST="$ROOM_HOST" \
      ROOM_PORT="$ROOM_PORT" \
      ROOM_READY_PORT="$ROOM_READY_PORT" \
      nohup java --enable-native-access=ALL-UNNAMED "-Djava.library.path=$LAROOM_NATIVE" -jar "$LAROOM_JAR" >"$LAROOM_LOG" 2>&1 &
      echo $! >"$LAROOM_PID"
      echo "LaRoom 已启动 (PID $(cat "$LAROOM_PID"), UDP :$ROOM_PORT)"
    fi
  else
    echo "提示: 未检测到 LaRoom 产物，仅启动了 LaServer。如需实时联机请放置 laroom/ 目录或单独启动 LaRoom。"
  fi

  echo "客户端连接地址: https://$(detect_ip):${SERVER_PORT}"
}

stop_proc() {
  local name="$1" pid_file="$2"
  if is_running "$pid_file"; then
    local pid
    pid="$(cat "$pid_file")"
    kill "$pid" 2>/dev/null || true
    for _ in $(seq 1 10); do
      kill -0 "$pid" 2>/dev/null || break
      sleep 1
    done
    kill -0 "$pid" 2>/dev/null && kill -9 "$pid" 2>/dev/null || true
    echo "已停止 $name (PID $pid)"
  fi
  rm -f "$pid_file"
}

status_all() {
  if is_running "$LASERVER_PID"; then
    echo "LaServer: running (PID $(cat "$LASERVER_PID"))"
  else
    echo "LaServer: stopped"
  fi
  if is_running "$LAROOM_PID"; then
    echo "LaRoom:   running (PID $(cat "$LAROOM_PID"))"
  else
    echo "LaRoom:   stopped"
  fi
}

case "${1:-start}" in
  start)
    start_all
    ;;
  stop)
    stop_proc "LaRoom" "$LAROOM_PID"
    stop_proc "LaServer" "$LASERVER_PID"
    ;;
  restart)
    "$0" stop
    "$0" start
    ;;
  status)
    status_all
    ;;
  logs)
    touch "$LASERVER_LOG" "$LAROOM_LOG"
    tail -f "$LASERVER_LOG" "$LAROOM_LOG"
    ;;
  *)
    echo "用法: $0 {start|stop|restart|status|logs}"
    exit 1
    ;;
esac
