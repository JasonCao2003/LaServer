package com.laserver.api.util;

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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 社交动态旁路 extra_data 存储及最近查询池记忆（对应 LaServer_PY extra_store.py / recent_query.py）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SocialFeedExtraStore {

    private static final String DEFAULT_POS = "(-10,0,-10)";
    private static final String DEFAULT_ORI = "(0,0,0,1)";
    private static final String DEFAULT_SCALE = "(1,1,1)";

    private final LaServerProperties properties;
    private final Object fileLock = new Object();
    private final Map<String, RecentQuery> recentQueries = new ConcurrentHashMap<>();

    public record RecentQuery(List<String> poolTypes, List<String> poolNames, int count, long timestamp) {
    }

    private File extraDir() {
        File base = StrUtil.isNotBlank(properties.getConfigDir())
                ? new File(properties.getConfigDir()).getParentFile()
                : new File("data");
        return new File(new File(base != null ? base : new File("."), "instance"), "feed_extra");
    }

    private String normalizeKey(String feedId) {
        if (StrUtil.isBlank(feedId)) {
            return "";
        }
        String bare = feedId.split(":")[0].replaceAll("[^0-9A-Za-z_.:-]", "");
        return StrUtil.subPre(bare, 128);
    }

    private File recordFile(String feedId) {
        return new File(extraDir(), normalizeKey(feedId) + ".json");
    }

    public void saveExtra(String feedId, Map<String, Object> extra, Boolean commentsEnabled,
                          List<String> tags, Boolean isPrivate) {
        String key = normalizeKey(feedId);
        if (StrUtil.isBlank(key) || extra == null) {
            return;
        }
        JSONObject record = new JSONObject();
        record.set("extra_data", extra);
        if (commentsEnabled != null) {
            record.set("comments_enabled", commentsEnabled);
        }
        if (tags != null) {
            record.set("tags", tags);
        }
        if (isPrivate != null) {
            record.set("private", isPrivate);
        }
        synchronized (fileLock) {
            try {
                File dir = extraDir();
                if (!dir.exists() && !dir.mkdirs()) {
                    return;
                }
                Files.writeString(recordFile(feedId).toPath(), record.toString(), StandardCharsets.UTF_8);
            } catch (Exception ex) {
                log.warn("feed_extra 保存失败({}): {}", feedId, ex.getMessage());
            }
        }
    }

    public JSONObject loadRecord(String feedId) {
        String key = normalizeKey(feedId);
        if (StrUtil.isBlank(key)) {
            return new JSONObject();
        }
        File file = recordFile(feedId);
        if (!file.isFile()) {
            return new JSONObject();
        }
        synchronized (fileLock) {
            try {
                return JSONUtil.readJSONObject(file, StandardCharsets.UTF_8);
            } catch (Exception ex) {
                return new JSONObject();
            }
        }
    }

    public Map<String, Object> feedExtra(String feedId) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("chunk_count", 0);
        result.put("ori", DEFAULT_ORI);
        result.put("pos", DEFAULT_POS);
        result.put("prompt_used", "");
        result.put("resource_id", "");
        result.put("scale", DEFAULT_SCALE);
        result.put("sub_type", 0);

        JSONObject rec = loadRecord(feedId);
        JSONObject extra = rec.getJSONObject("extra_data");
        if (extra != null) {
            for (String k : extra.keySet()) {
                result.put(k, extra.get(k));
            }
        }
        return result;
    }

    public boolean commentsEnabled(String feedId) {
        JSONObject rec = loadRecord(feedId);
        return rec.getBool("comments_enabled", true);
    }

    public List<String> tags(String feedId, List<String> fallback) {
        JSONObject rec = loadRecord(feedId);
        JSONArray arr = rec.getJSONArray("tags");
        if (arr == null) {
            return fallback;
        }
        List<String> out = new ArrayList<>(arr.size());
        for (int i = 0; i < arr.size(); i++) {
            String s = arr.getStr(i);
            if (s != null) {
                out.add(s);
            }
        }
        return out;
    }

    public String findFeedIdByResourceId(String resourceId) {
        if (StrUtil.isBlank(resourceId)) {
            return null;
        }
        File dir = extraDir();
        if (!dir.isDirectory()) {
            return null;
        }
        File[] files = dir.listFiles((d, name) -> name.endsWith(".json"));
        if (files == null) {
            return null;
        }
        for (File f : files) {
            try {
                JSONObject rec = JSONUtil.readJSONObject(f, StandardCharsets.UTF_8);
                JSONObject extra = rec.getJSONObject("extra_data");
                if (extra != null && resourceId.equals(extra.getStr("resource_id"))) {
                    String name = f.getName();
                    return name.substring(0, name.length() - 5);
                }
            } catch (Exception ignored) {
                // ignore malformed file
            }
        }
        return null;
    }

    public void rememberQuery(String userId, String session, List<String> poolTypes, List<String> poolNames, int count) {
        String key = StrUtil.nullToEmpty(userId) + ":" + StrUtil.nullToEmpty(session);
        recentQueries.put(key, new RecentQuery(
                poolTypes != null ? List.copyOf(poolTypes) : List.of(),
                poolNames != null ? List.copyOf(poolNames) : List.of(),
                count,
                System.currentTimeMillis() / 1000L
        ));
    }

    public RecentQuery recallQuery(String userId, String session, int wantCount) {
        String key = StrUtil.nullToEmpty(userId) + ":" + StrUtil.nullToEmpty(session);
        RecentQuery rq = recentQueries.get(key);
        if (rq == null) {
            return null;
        }
        long now = System.currentTimeMillis() / 1000L;
        if (now - rq.timestamp() > 30L) {
            return null;
        }
        return rq;
    }
}
