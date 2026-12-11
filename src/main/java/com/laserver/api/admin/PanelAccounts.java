package com.laserver.api.admin;

import com.fasterxml.jackson.databind.*;
import com.laserver.api.config.LaServerProperties;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
class PanelAccounts {
    record Currency(String column, String label) {}
    static final List<Currency> CURRENCIES = List.of(new Currency("candles","白蜡烛"), new Currency("heart","爱心"),
            new Currency("prestige","升华蜡烛"), new Currency("season_candle","季节蜡烛"), new Currency("season_heart","季节爱心"),
            new Currency("season_pass_token","季票代币"), new Currency("wax","烛火"), new Currency("prestige_wax","红烛火"),
            new Currency("heart_wax","心火"), new Currency("season_wax","季烛火"));
    private static final String SELECT = "select u.id, u.device_name, u.is_banned, "
            + String.join(", ", CURRENCIES.stream().map(c -> "coalesce(c."+c.column()+",0) as "+c.column()).toList())
            + " from `user` u left join user_currency c on c.user_id=u.id ";
    private final com.laserver.api.util.FriendEntryHelper friendEntries;
    private final JdbcTemplate db;
    private final LaServerProperties properties;
    private final ObjectMapper json;

    List<Map<String,Object>> search(String query) {
        return db.queryForList(SELECT + "where locate(lower(?),lower(u.id))>0 or locate(lower(?),lower(u.device_name))>0 order by u.created_at desc,u.id",
                query, query);
    }

    Optional<Map<String,Object>> find(String id) {
        return db.queryForList(SELECT+"where u.id=?",id).stream().findFirst();
    }

    List<Map<String,Object>> friends(String id) {
        return db.queryForList("""
                select f.friend_id, coalesce(nullif(s.nickname,''), u.device_name,'') as label
                from friendship f join friendship r on r.user_id=f.friend_id and r.friend_id=f.user_id
                join `user` u on u.id=f.friend_id
                left join friend_status s on s.user_id=f.user_id and s.friend_id=f.friend_id
                where f.user_id=? and f.friend_id<>? and f.status='active' and r.status='active'
                order by label, f.friend_id
                """, id,id);
    }

    @Transactional
    public void unlockFriendTree(String id, String friend) {
        var pair = db.queryForList("""
                select status from friendship where (user_id=? and friend_id=?) or (user_id=? and friend_id=?)
                order by user_id for update
                """, String.class,id,friend,friend,id);
        if (pair.size()!=2 || !pair.stream().allMatch("active"::equals))
            throw new IllegalArgumentException("请选择已互加且未屏蔽的好友");
        String dir = properties.getConfigDir();
        try {
            var defs = json.readTree(Path.of(dir.isBlank() ? "data/config" : dir,
                    "relationship_abilities.json").toFile()).path("relationship_defs");
            Set<Integer> unlocked = new LinkedHashSet<>();
            for (var node : defs) {
                if (node.path("enabled").asBoolean(true) && node.path("permanent").asBoolean(true)
                        && node.path("id").asInt() > 0) unlocked.add(node.get("id").asInt());
            }
            if (unlocked.isEmpty()) throw new IllegalArgumentException("配置中没有可解锁的好友能力");
            friendEntries.ensureRelationship(id, friend, false);
            for (String owner : List.of(id, friend)) {
                String target = owner.equals(id) ? friend : id;
                String current = db.queryForObject("select abilities from friend_status where user_id=? and friend_id=? for update",
                        String.class, owner, target);
                Set<Integer> abilities = new LinkedHashSet<>(friendEntries.parseIntList(current));
                abilities.addAll(unlocked);
                db.update("update friend_status set abilities=?,updated_at=current_timestamp where user_id=? and friend_id=?",
                        json.writeValueAsString(abilities),owner,target);
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("无法读取好友能力配置",e);
        }
    }

    @Transactional
    public void change(String id, String action, String currency, String value, String days, String reason) {
        if (db.queryForList("select id from `user` where id=? for update", String.class,id).isEmpty())
            throw new IllegalArgumentException("账号不存在");
        switch (action) {
            case "currency" -> {
                if (CURRENCIES.stream().noneMatch(c -> c.column().equals(currency))) throw new IllegalArgumentException("货币类型无效");
                long balance = number(value);
                if (db.queryForObject("select count(*) from user_currency where user_id=?", Integer.class,id) == 0)
                    db.update("insert into user_currency(user_id) values (?)",id);
                db.update("update user_currency set "+currency+"=?,updated_at=current_timestamp where user_id=?",balance,id);
            }
            case "ban" -> {
                long count = number(days);
                if (count > 365000) throw new IllegalArgumentException("封禁天数过大");
                long duration = count * 86400;
                Instant start = Instant.now();
                Instant end = start.plusSeconds(duration);
                db.update("update `user` set is_banned=1,ban_duration=?,ban_start_time=?,ban_end_time=? where id=?",
                        duration,start.getEpochSecond(),count==0 ? 0 : end.getEpochSecond(),id);
                db.update("insert into infraction(user_id,infraction_type,reason,severity,status,start_time,end_time,created_at) values (?,'ban',?,'high','active',?,?,current_timestamp)",
                        id,reason.isBlank() ? "管理员封禁" : reason,Timestamp.from(start),count==0 ? null : Timestamp.from(end));
            }
            case "unban" -> {
                db.update("update `user` set is_banned=0,ban_duration=0,ban_start_time=0,ban_end_time=0 where id=?",id);
                db.update("update infraction set status='resolved' where user_id=? and status='active'",id);
            }
            case "items", "progress" -> unlock(id,action.equals("progress"));
            default -> throw new IllegalArgumentException("未知操作");
        }
    }

    private long number(String raw) {
        try {
            long result = Long.parseLong(raw);
            if (result >= 0) return result;
        } catch (NumberFormatException ignored) { }
        throw new IllegalArgumentException("请输入有效的非负整数");
    }

    private void unlock(String id, boolean progress) {
        String dir = properties.getConfigDir();
        String file = progress ? "kaiquantu.json" : "full_unlocks_template.json";
        JsonNode rows;
        try {
            rows = json.readTree(Path.of(dir.isBlank() ? "data/config" : dir,file).toFile())
                    .path(progress ? "status_unlocks" : "unlocks");
        } catch (IOException e) {
            throw new IllegalArgumentException("无法读取配置文件 "+file,e);
        }
        List<Object[]> batch = new ArrayList<>();
        long now = Instant.now().getEpochSecond();
        for (JsonNode row : rows) {
            String name = row.path("name").asText("");
            if (!name.isBlank()) batch.add(new Object[]{id,name,row.path("type").asText(progress ? "level" : "spiritshop"),
                    row.path(progress ? "unlocked_at" : "created_at").asLong(now)});
        }
        if (batch.isEmpty()) throw new IllegalArgumentException("配置中没有可解锁的条目");
        String sql = progress ? "insert into status_unlock(user_id,name,unlock_type,ack,unlocked_at,created_at) values (?,?,?,true,?,current_timestamp)"
                : "insert into unlock_item(user_id,name,unlock_type,ack,created_at) values (?,?,?,true,?)";
        db.batchUpdate(sql+" on duplicate key update ack=true",batch);
        if (progress) db.update("delete from status_unlock_deleted where user_id=?",id);
    }
}
