#!/usr/bin/env bash
set -euo pipefail

MYSQL_CONTAINER="${LASERVER_MYSQL_CONTAINER:-laserver-mysql}"
NGINX_CONTAINER="${LASERVER_NGINX_CONTAINER:-laserver-nginx}"
MYSQL_DB="${LASERVER_MYSQL_DB:-laserver}"
CONFIG_DIR="${LASERVER_CONFIG_DIR:-/home/jason/Projects/SKY/LaServer/data/config}"

CURRENCY_COLS=(candles heart prestige season_candle season_heart season_pass_token wax prestige_wax heart_wax season_wax)
CURRENCY_LABELS=(
  "白蜡烛 (candles)"
  "爱心 (heart)"
  "红蜡烛 / 升华蜡烛 (prestige)"
  "季节蜡烛 (season_candle)"
  "季节爱心 (season_heart)"
  "季票代币 (season_pass_token)"
  "烛火 (wax)"
  "红烛火 (prestige_wax)"
  "心火 (heart_wax)"
  "季烛火 (season_wax)"
)

get_mysql_password() {
  if [[ -n "${LASERVER_MYSQL_PASSWORD:-}" ]]; then
    printf '%s' "$LASERVER_MYSQL_PASSWORD"
    return
  fi
  docker exec "$MYSQL_CONTAINER" printenv MYSQL_ROOT_PASSWORD
}

run_sql() {
  local pw
  pw="$(get_mysql_password)"
  docker exec -i "$MYSQL_CONTAINER" mysql -uroot "-p${pw}" -D "$MYSQL_DB" --batch --raw --skip-column-names 2> >(grep -v "Using a password on the command line" >&2 || true)
}

sql_escape() {
  local s="$1"
  s="${s//\\/\\\\}"
  s="${s//\'/\\\'}"
  printf "'%s'" "$s"
}

load_users() {
  run_sql <<'SQL'
SELECT u.id,
       COALESCE(NULLIF(u.device_name, ''), '-'),
       COALESCE(u.is_banned, 0),
       COALESCE(u.ban_end_time, 0),
       COALESCE(u.is_authorized, 0),
       COALESCE(c.candles, 0),
       COALESCE(c.heart, 0),
       COALESCE(c.prestige, 0),
       COALESCE(c.season_candle, 0),
       COALESCE(c.season_heart, 0)
FROM `user` u
LEFT JOIN `user_currency` c ON u.id = c.user_id
ORDER BY u.created_at DESC, u.id ASC;
SQL
}

select_user() {
  mapfile -t USER_ROWS < <(load_users)
  echo ""
  echo "=== 账户列表 ==="
  if (( ${#USER_ROWS[@]} == 0 )); then
    echo "（暂无账户）"
    return 1
  fi
  printf "%-4s %-36s %-22s %-6s %6s %6s %6s %6s %6s\n" "序号" "用户ID" "设备" "状态" "白蜡" "心" "红蜡" "季蜡" "季心"
  printf '%s\n' "------------------------------------------------------------------------------------------------------------"
  local i=1
  for row in "${USER_ROWS[@]}"; do
    IFS=$'\t' read -r uid dev banned ban_end auth candles heart prestige scandle sheart <<< "$row"
    local status="正常"
    [[ "$banned" == "1" ]] && status="封禁"
    printf "%-4s %-36s %-22.22s %-6s %6s %6s %6s %6s %6s\n" \
      "$i" "$uid" "$dev" "$status" "$candles" "$heart" "$prestige" "$scandle" "$sheart"
    ((i++))
  done

  echo ""
  read -r -p "请输入账户序号或用户ID前缀（0 返回）: " choice
  [[ -z "$choice" || "$choice" == "0" ]] && return 1

  if [[ "$choice" =~ ^[0-9]+$ ]] && (( choice >= 1 && choice <= ${#USER_ROWS[@]} )); then
    SELECTED_ROW="${USER_ROWS[$((choice - 1))]}"
    return 0
  fi

  local matched="" count=0
  for row in "${USER_ROWS[@]}"; do
    local uid="${row%%$'\t'*}"
    if [[ "$uid" == "$choice"* ]]; then
      matched="$row"
      ((count++))
    fi
  done
  if (( count == 1 )); then
    SELECTED_ROW="$matched"
    return 0
  fi
  echo "未找到唯一匹配的账户。"
  return 1
}

ban_or_unban() {
  local uid="$1" dev="$2" banned="$3"
  local status="正常"
  [[ "$banned" == "1" ]] && status="封禁"
  echo ""
  echo "当前账户: $uid ($dev) 状态: $status"
  echo "1. 封禁账号"
  echo "2. 解封账号"
  echo "0. 返回"
  read -r -p "请选择: " op
  case "$op" in
    1)
      read -r -p "请输入封禁天数（0 表示永久封禁，默认 0）: " days
      days="${days:-0}"
      if ! [[ "$days" =~ ^[0-9]+$ ]]; then
        echo "天数必须是非负整数。"
        return
      fi
      read -r -p "请输入封禁原因（默认 管理员封禁）: " reason
      reason="${reason:-管理员封禁}"
      local now duration end_time end_sql uid_sql reason_sql
      now="$(date +%s)"
      duration=$(( days * 86400 ))
      if (( days == 0 )); then
        end_time=0
        end_sql="NULL"
      else
        end_time=$(( now + duration ))
        end_sql="FROM_UNIXTIME($end_time)"
      fi
      uid_sql="$(sql_escape "$uid")"
      reason_sql="$(sql_escape "$reason")"
      run_sql <<SQL
UPDATE \`user\`
SET \`is_banned\` = 1,
    \`ban_duration\` = $duration,
    \`ban_start_time\` = $now,
    \`ban_end_time\` = $end_time
WHERE \`id\` = $uid_sql;
INSERT INTO \`infraction\`
    (\`user_id\`, \`infraction_type\`, \`reason\`, \`severity\`, \`status\`, \`start_time\`, \`end_time\`, \`created_at\`)
VALUES
    ($uid_sql, 'ban', $reason_sql, 'high', 'active', FROM_UNIXTIME($now), $end_sql, NOW(6));
SQL
      if (( days == 0 )); then
        echo "已永久封禁账号。"
      else
        echo "已封禁账号 ${days} 天。"
      fi
      ;;
    2)
      local uid_sql
      uid_sql="$(sql_escape "$uid")"
      run_sql <<SQL
UPDATE \`user\`
SET \`is_banned\` = 0,
    \`ban_duration\` = 0,
    \`ban_start_time\` = 0,
    \`ban_end_time\` = 0
WHERE \`id\` = $uid_sql;
UPDATE \`infraction\`
SET \`status\` = 'resolved'
WHERE \`user_id\` = $uid_sql AND \`status\` = 'active';
SQL
      echo "已解封账号。"
      ;;
  esac
}

edit_currency() {
  local uid="$1"
  local uid_sql
  uid_sql="$(sql_escape "$uid")"
  local row
  row="$(run_sql <<< "SELECT candles, heart, prestige, season_candle, season_heart, season_pass_token, wax, prestige_wax, heart_wax, season_wax FROM \`user_currency\` WHERE \`user_id\` = $uid_sql LIMIT 1;")"
  if [[ -z "$row" ]]; then
    run_sql <<< "INSERT INTO \`user_currency\` (\`user_id\`, \`updated_at\`) VALUES ($uid_sql, NOW(6));"
    row="0	0	0	0	0	0	3	0	0	0"
  fi
  IFS=$'\t' read -r -a cur_vals <<< "$row"

  while true; do
    echo ""
    echo "=== 修改货币: $uid ==="
    local i
    for (( i=0; i<${#CURRENCY_COLS[@]}; i++ )); do
      printf "%2d. %-32s 当前值: %s\n" $((i+1)) "${CURRENCY_LABELS[$i]}" "${cur_vals[$i]:-0}"
    done
    echo " 0. 返回"
    read -r -p "请选择要修改的货币编号: " idx
    [[ -z "$idx" || "$idx" == "0" ]] && return
    if ! [[ "$idx" =~ ^[0-9]+$ ]] || (( idx < 1 || idx > ${#CURRENCY_COLS[@]} )); then
      echo "无效编号。"
      continue
    fi
    local pos=$((idx - 1))
    local col="${CURRENCY_COLS[$pos]}"
    local label="${CURRENCY_LABELS[$pos]}"
    read -r -p "请输入 $label 的新数值: " new_val
    if ! [[ "$new_val" =~ ^[0-9]+$ ]]; then
      echo "数值必须是非负整数。"
      continue
    fi
    run_sql <<< "UPDATE \`user_currency\` SET \`$col\` = $new_val, \`updated_at\` = NOW(6) WHERE \`user_id\` = $uid_sql;"
    cur_vals[$pos]="$new_val"
    echo "已更新 $label = $new_val。"
  done
}

unlock_all_items() {
  local uid="$1"
  local tpl="$CONFIG_DIR/full_unlocks_template.json"
  if [[ ! -f "$tpl" ]]; then
    echo "未找到模板文件: $tpl"
    return
  fi
  local now uid_esc total
  now="$(date +%s)"
  uid_esc="${uid//\'/\\\'}"
  total="$(jq '.unlocks | length' "$tpl")"
  echo "正在写入 $total 项物品解锁到 unlock_item ..."
  {
    echo "INSERT INTO \`unlock_item\` (\`user_id\`, \`name\`, \`unlock_type\`, \`ack\`, \`created_at\`) VALUES"
    jq -r --arg uid "$uid_esc" --argjson now "$now" '
      .unlocks
      | map(select(.name != null and .name != ""))
      | to_entries[]
      | (if .key > 0 then "," else "" end)
        + "(\x27" + $uid + "\x27, \x27" + (.value.name | gsub("\\\\"; "\\\\") | gsub("\x27"; "\\\x27"))
        + "\x27, \x27" + ((.value.type // "spiritshop") | gsub("\\\\"; "\\\\") | gsub("\x27"; "\\\x27"))
        + "\x27, 1, " + ((.value.created_at // $now) | tostring) + ")"
    ' "$tpl"
    echo "ON DUPLICATE KEY UPDATE \`ack\` = 1;"
  } | run_sql
  echo "已完成全物品解锁（共 $total 项）。"
}

unlock_game_progress() {
  local uid="$1"
  local cfg="$CONFIG_DIR/kaiquantu.json"
  if [[ ! -f "$cfg" ]]; then
    echo "未找到流程配置文件: $cfg"
    return
  fi
  local now uid_esc total
  now="$(date +%s)"
  uid_esc="${uid//\'/\\\'}"
  total="$(jq '.status_unlocks | length' "$cfg")"
  echo "正在写入 $total 个游戏流程节点到 status_unlock ..."
  {
    echo "INSERT INTO \`status_unlock\` (\`user_id\`, \`name\`, \`unlock_type\`, \`ack\`, \`unlocked_at\`, \`created_at\`) VALUES"
    jq -r --arg uid "$uid_esc" --argjson now "$now" '
      .status_unlocks
      | map(select(.name != null and .name != ""))
      | to_entries[]
      | (if .key > 0 then "," else "" end)
        + "(\x27" + $uid + "\x27, \x27" + (.value.name | gsub("\\\\"; "\\\\") | gsub("\x27"; "\\\x27"))
        + "\x27, \x27" + ((.value.type // "level") | gsub("\\\\"; "\\\\") | gsub("\x27"; "\\\x27"))
        + "\x27, 1, " + ((.value.unlocked_at // $now) | tostring) + ", NOW(6))"
    ' "$cfg"
    echo "ON DUPLICATE KEY UPDATE \`ack\` = 1;"
    echo "DELETE FROM \`status_unlock_deleted\` WHERE \`user_id\` = '$uid_esc';"
  } | run_sql
  echo "已完成游戏流程解锁（共 $total 个节点）。"
}

account_menu() {
  select_user || return 0
  IFS=$'\t' read -r uid _ <<< "$SELECTED_ROW"
  while true; do
    local current_row
    current_row="$(load_users | awk -F'\t' -v id="$uid" '$1 == id {print; exit}')"
    [[ -n "$current_row" ]] && SELECTED_ROW="$current_row"
    IFS=$'\t' read -r uid dev banned ban_end auth candles heart prestige scandle sheart <<< "$SELECTED_ROW"
    local status="正常"
    [[ "$banned" == "1" ]] && status="封禁"
    echo ""
    echo "=== 账户操作: $uid ($dev) [$status] ==="
    echo "当前货币: 白蜡=$candles 心=$heart 红蜡=$prestige 季蜡=$scandle 季心=$sheart"
    echo "1. 封禁 / 解封账号"
    echo "2. 修改账户货币（心、蜡烛、红蜡烛等）"
    echo "3. 全物品解锁"
    echo "4. 游戏流程解锁（全图/先祖/节点）"
    echo "0. 返回主菜单"
    read -r -p "请选择操作: " op
    case "$op" in
      1) ban_or_unban "$uid" "$dev" "$banned" ;;
      2) edit_currency "$uid" ;;
      3) unlock_all_items "$uid" ;;
      4) unlock_game_progress "$uid" ;;
      0) return ;;
      *) echo "无效选项。" ;;
    esac
  done
}

fetch_recent_requests() {
  docker logs --tail 300 "$NGINX_CONTAINER" 2>&1 \
    | awk '
      match($0, /^([0-9.]+) [^ ]+ [^ ]+ \[([^\]]+)\] "([A-Z]+) ([^" ]+) [^"]+" ([0-9]{3}) ([0-9]+) /, m) {
        printf "%s\t%s\t%s\t%s\t%s\t%s\n", m[2], m[1], m[3], m[5], m[6], m[4]
      }
    ' | tail -n 10
}

monitor_requests() {
  local once="${1:-0}"
  local stopped=0
  trap 'stopped=1' INT
  while (( stopped == 0 )); do
    [[ "$once" == "0" ]] && clear
    echo "=== 请求管理：最近 10 条请求（每 2 秒自动刷新，Ctrl+C 返回）==="
    printf "%-26s %-15s %-6s %-5s %7s  %s\n" "时间" "来源IP" "方法" "状态" "字节" "路径"
    printf '%s\n' "-------------------------------------------------------------------"
    local rows
    rows="$(fetch_recent_requests || true)"
    if [[ -z "$rows" ]]; then
      echo "（暂无请求日志）"
    else
      while IFS=$'\t' read -r ts ip method status size path; do
        printf "%-26s %-15s %-6s %-5s %7s  %s\n" "$ts" "$ip" "$method" "$status" "$size" "$path"
      done <<< "$rows"
    fi
    [[ "$once" == "1" ]] && break
    sleep 2 || true
  done
  trap - INT
  echo ""
}

case "${1:-}" in
  --check)
    u_cnt="$(load_users | wc -l)"
    r_cnt="$(fetch_recent_requests | wc -l)"
    echo "check ok: users=$u_cnt, recent_requests=$r_cnt"
    exit 0
    ;;
  --requests-once)
    monitor_requests 1
    exit 0
    ;;
esac

while true; do
  echo ""
  echo "====== LaServer 管理控制台 ======"
  echo "1. 账户管理（封禁/解封、货币、全物品解锁、游戏流程解锁）"
  echo "2. 请求管理（动态展示最近 10 条请求）"
  echo "0. 退出"
  read -r -p "请选择功能: " choice
  case "$choice" in
    1) account_menu ;;
    2) monitor_requests 0 ;;
    0) echo "再见。"; exit 0 ;;
    *) echo "无效选项。" ;;
  esac
done
