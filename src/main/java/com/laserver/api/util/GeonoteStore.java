package com.laserver.api.util;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.laserver.api.config.LaServerProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 任务留言/神龛留言持久化存储（对应 LaServer_PY helpers/geonote_store.py）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GeonoteStore {

    private static final int MAX_NOTES = 1000;

    private final LaServerProperties properties;
    private final Object lock = new Object();

    private File noteFile() {
        File base = StrUtil.isNotBlank(properties.getConfigDir())
                ? new File(properties.getConfigDir()).getParentFile()
                : new File("data");
        return new File(new File(base != null ? base : new File("."), "instance"), "geonotes.json");
    }

    private List<JSONObject> loadAll() {
        File file = noteFile();
        if (!file.isFile()) {
            return new ArrayList<>();
        }
        try {
            JSONObject obj = JSONUtil.readJSONObject(file, StandardCharsets.UTF_8);
            JSONArray arr = obj.getJSONArray("geonotes");
            List<JSONObject> out = new ArrayList<>();
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject g = arr.getJSONObject(i);
                    if (g != null) {
                        out.add(g);
                    }
                }
            }
            return out;
        } catch (Exception ex) {
            log.warn("geonotes 读取失败: {}", ex.getMessage());
            return new ArrayList<>();
        }
    }

    private void saveAll(List<JSONObject> notes) {
        try {
            File file = noteFile();
            File dir = file.getParentFile();
            if (dir != null && !dir.exists() && !dir.mkdirs()) {
                return;
            }
            int fromIdx = Math.max(0, notes.size() - MAX_NOTES);
            List<JSONObject> trimmed = notes.subList(fromIdx, notes.size());
            JSONObject root = new JSONObject();
            root.set("geonotes", trimmed);
            Files.writeString(file.toPath(), root.toString(), StandardCharsets.UTF_8);
        } catch (Exception ex) {
            log.warn("geonotes 保存失败: {}", ex.getMessage());
        }
    }

    public Map<String, Object> create(String author, String authorName, String message,
                                      String poolType, String poolName, Object levelId,
                                      long levelHash, List<Double> pos, long parentGuid,
                                      List<Double> parentRelPos, List<Double> camDir, boolean bug) {
        String msg = StrUtil.trim(message);
        if (StrUtil.isBlank(author) || StrUtil.isBlank(msg)) {
            return null;
        }
        String gid = "gn_" + Long.toHexString(System.currentTimeMillis()) + "_" + IdUtil.fastSimpleUUID().substring(0, 6);
        long now = System.currentTimeMillis() / 1000L;
        List<Double> pos3 = normalizeVec3(pos);

        JSONObject note = new JSONObject();
        note.set("geonote_id", gid);
        note.set("id", gid);
        note.set("pool_type", StrUtil.blankToDefault(poolType, "SeasonMeditationShrineNormal"));
        note.set("pool_name", StrUtil.nullToEmpty(poolName));
        note.set("message", StrUtil.subPre(msg, 500));
        note.set("author_id", author);
        note.set("creator", author);
        note.set("author_name", StrUtil.blankToDefault(authorName, StrUtil.subPre(author, 8)));
        note.set("created_at", now);
        note.set("level_id", levelId != null ? levelId : 0);
        note.set("level_hash", levelHash);
        note.set("pos", pos3);
        note.set("pos_x", pos3.get(0));
        note.set("pos_y", pos3.get(1));
        note.set("pos_z", pos3.get(2));
        note.set("parent_guid", parentGuid);
        note.set("parent_rel_pos", normalizeVec3(parentRelPos));
        note.set("cam_dir", normalizeVec3(camDir));
        note.set("likes", 0);
        note.set("liked", false);
        note.set("visible", true);
        note.set("reported", false);
        note.set("emoji_id", 0);
        note.set("bug", bug);

        synchronized (lock) {
            List<JSONObject> notes = loadAll();
            notes.add(note);
            saveAll(notes);
        }
        return toClient(note, author);
    }

    public Map<String, Object> edit(String gid, String message, String viewer) {
        if (StrUtil.isBlank(gid) || StrUtil.isBlank(message)) {
            return null;
        }
        synchronized (lock) {
            List<JSONObject> notes = loadAll();
            for (JSONObject g : notes) {
                if (gid.equals(g.getStr("geonote_id")) || gid.equals(g.getStr("id"))) {
                    if (StrUtil.isBlank(viewer) || viewer.equals(g.getStr("author_id")) || viewer.equals(g.getStr("creator"))) {
                        g.set("message", StrUtil.subPre(message.trim(), 500));
                        saveAll(notes);
                        return toClient(g, viewer);
                    }
                }
            }
        }
        return null;
    }

    public Map<String, Object> mutate(String gid, Boolean liked, Boolean visible,
                                      Boolean reported, Integer emojiId, String viewer) {
        if (StrUtil.isBlank(gid)) {
            return null;
        }
        synchronized (lock) {
            List<JSONObject> notes = loadAll();
            for (JSONObject g : notes) {
                if (gid.equals(g.getStr("geonote_id")) || gid.equals(g.getStr("id"))) {
                    if (liked != null) {
                        boolean prev = g.getBool("liked", false);
                        g.set("liked", liked);
                        int likes = g.getInt("likes", 0);
                        if (liked && !prev) {
                            g.set("likes", likes + 1);
                        } else if (!liked && prev) {
                            g.set("likes", Math.max(0, likes - 1));
                        }
                    }
                    if (visible != null) {
                        g.set("visible", visible);
                    }
                    if (reported != null) {
                        g.set("reported", reported);
                    }
                    if (emojiId != null) {
                        g.set("emoji_id", emojiId);
                    }
                    saveAll(notes);
                    return toClient(g, viewer);
                }
            }
        }
        return null;
    }

    public void delete(String gid, String viewer, boolean bugOnly) {
        if (StrUtil.isBlank(gid)) {
            return;
        }
        synchronized (lock) {
            List<JSONObject> notes = loadAll();
            boolean changed = notes.removeIf(g -> {
                boolean idMatch = gid.equals(g.getStr("geonote_id")) || gid.equals(g.getStr("id"));
                boolean ownerMatch = StrUtil.isBlank(viewer)
                        || viewer.equals(g.getStr("author_id"))
                        || viewer.equals(g.getStr("creator"));
                boolean bugMatch = !bugOnly || g.getBool("bug", false);
                return idMatch && ownerMatch && bugMatch;
            });
            if (changed) {
                saveAll(notes);
            }
        }
    }

    public Map<String, Object> payload(String userId, Object levelId, int limit, boolean bug) {
        List<JSONObject> notes;
        synchronized (lock) {
            notes = loadAll();
        }
        List<JSONObject> filtered = new ArrayList<>();
        for (JSONObject g : notes) {
            if (g.getBool("bug", false) != bug) {
                continue;
            }
            if (levelId != null && !"".equals(String.valueOf(levelId)) && !"0".equals(String.valueOf(levelId))) {
                if (!String.valueOf(levelId).equals(String.valueOf(g.get("level_id")))) {
                    continue;
                }
            }
            filtered.add(g);
        }
        filtered.sort(Comparator.comparingLong((JSONObject g) -> g.getLong("created_at", 0L)).reversed());
        if (limit > 0 && filtered.size() > limit) {
            filtered = filtered.subList(0, limit);
        }

        List<Map<String, Object>> items = new ArrayList<>(filtered.size());
        List<Map<String, Object>> likes = new ArrayList<>(filtered.size());
        List<Map<String, Object>> social = new ArrayList<>(filtered.size());
        for (JSONObject g : filtered) {
            Map<String, Object> item = toClient(g, userId);
            items.add(item);

            Map<String, Object> likeEntry = new LinkedHashMap<>();
            likeEntry.put("geonote_id", item.get("geonote_id"));
            likeEntry.put("id", item.get("id"));
            likeEntry.put("likes", item.get("likes"));
            likes.add(likeEntry);

            Map<String, Object> socialEntry = new LinkedHashMap<>();
            socialEntry.put("geonote_id", item.get("geonote_id"));
            socialEntry.put("id", item.get("id"));
            socialEntry.put("liked", Boolean.TRUE.equals(item.get("liked")) ? 1 : 0);
            socialEntry.put("visible", Boolean.TRUE.equals(item.get("visible")) ? 1 : 0);
            socialEntry.put("reported", Boolean.TRUE.equals(item.get("reported")) ? 1 : 0);
            socialEntry.put("emoji_id", item.get("emoji_id"));
            social.add(socialEntry);
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("geonotes", items);
        resp.put("likes", likes);
        resp.put("emojis", List.of());
        resp.put("social", social);
        return resp;
    }

    private Map<String, Object> toClient(JSONObject g, String viewer) {
        String gid = StrUtil.blankToDefault(g.getStr("geonote_id"), g.getStr("id"));
        String author = StrUtil.blankToDefault(g.getStr("author_id"), g.getStr("creator"));
        String name = StrUtil.blankToDefault(g.getStr("author_name"), StrUtil.subPre(author, 8));
        long created = g.getLong("created_at", 0L);
        List<Double> pos = normalizeVec3(g.getJSONArray("pos"));

        Map<String, Object> item = new LinkedHashMap<>();
        item.put("geonote_id", gid);
        item.put("pool_type", g.getStr("pool_type", "SeasonMeditationShrineNormal"));
        item.put("pool_name", g.getStr("pool_name", ""));
        item.put("message", g.getStr("message", ""));
        item.put("author_id", author);
        item.put("author_name", name);
        item.put("created_at", created);
        item.put("level_id", g.get("level_id") != null ? g.get("level_id") : 0);
        item.put("pos_x", pos.get(0));
        item.put("pos_y", pos.get(1));
        item.put("pos_z", pos.get(2));
        item.put("id", gid);
        item.put("creator", author);
        item.put("creator_nickname", name);
        item.put("created_time", created);
        item.put("pos", pos);
        item.put("level_hash", g.getLong("level_hash", 0L));
        item.put("parent_guid", g.getLong("parent_guid", 0L));
        item.put("parent_rel_pos", normalizeVec3(g.getJSONArray("parent_rel_pos")));
        item.put("cam_dir", normalizeVec3(g.getJSONArray("cam_dir")));
        item.put("likes", g.getInt("likes", 0));
        item.put("liked", g.getBool("liked", false));
        item.put("visible", g.getBool("visible", true));
        item.put("reported", g.getBool("reported", false));
        item.put("emoji_id", g.getInt("emoji_id", 0));
        item.put("bug", g.getBool("bug", false));
        item.put("is_mine", StrUtil.isNotBlank(viewer) && viewer.equals(author));
        return item;
    }

    public static List<Double> normalizeVec3(Object raw) {
        List<Double> base = new ArrayList<>(List.of(0.0, 0.0, 0.0));
        if (raw instanceof List<?> list) {
            for (int i = 0; i < Math.min(3, list.size()); i++) {
                if (list.get(i) instanceof Number n) {
                    base.set(i, n.doubleValue());
                } else if (list.get(i) != null) {
                    try {
                        base.set(i, Double.parseDouble(String.valueOf(list.get(i))));
                    } catch (NumberFormatException ignored) {
                        // keep 0.0
                    }
                }
            }
        } else if (raw instanceof String s) {
            String[] parts = s.replace("(", " ").replace(")", " ").replace("[", " ").replace("]", " ")
                    .replace(",", " ").trim().split("\\s+");
            int idx = 0;
            for (String p : parts) {
                if (idx >= 3) {
                    break;
                }
                try {
                    base.set(idx++, Double.parseDouble(p));
                } catch (NumberFormatException ignored) {
                    // skip non-numeric
                }
            }
        }
        return base;
    }
}
