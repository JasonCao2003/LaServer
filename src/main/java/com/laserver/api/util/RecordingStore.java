package com.laserver.api.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.laserver.api.config.LaServerProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 留影蜡烛数据存储（对应 LaServer_PY service/recording/store.py + v2.py）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RecordingStore {

    private final LaServerProperties properties;
    private final Object lock = new Object();

    public File recDir() {
        File base = StrUtil.isNotBlank(properties.getConfigDir())
                ? new File(properties.getConfigDir()).getParentFile()
                : new File("data");
        return new File(new File(base != null ? base : new File("."), "instance"), "recordings");
    }

    public String safeId(String id) {
        if (StrUtil.isBlank(id)) {
            return "";
        }
        return StrUtil.subPre(id.replaceAll("[^0-9A-Za-z_.:-]", ""), 128);
    }

    private File metaFile(String rid) {
        return new File(recDir(), safeId(rid) + ".json");
    }

    public File ndjsonFile(String rid) {
        return new File(recDir(), safeId(rid) + ".ndjson");
    }

    public void saveMeta(String rid, JSONObject record) {
        String safe = safeId(rid);
        if (StrUtil.isBlank(safe) || record == null) {
            return;
        }
        synchronized (lock) {
            try {
                File dir = recDir();
                if (!dir.exists() && !dir.mkdirs()) {
                    return;
                }
                Files.writeString(metaFile(safe).toPath(), record.toString(), StandardCharsets.UTF_8);
            } catch (Exception ex) {
                log.warn("recording meta 保存失败({}): {}", safe, ex.getMessage());
            }
        }
    }

    public JSONObject loadMeta(String rid) {
        String safe = safeId(rid);
        if (StrUtil.isBlank(safe)) {
            return null;
        }
        File file = metaFile(safe);
        if (!file.isFile()) {
            return null;
        }
        synchronized (lock) {
            try {
                return JSONUtil.readJSONObject(file, StandardCharsets.UTF_8);
            } catch (Exception ex) {
                return null;
            }
        }
    }

    public JSONObject latestMeta(String userId, String levelId) {
        File dir = recDir();
        if (!dir.isDirectory()) {
            return null;
        }
        File[] files = dir.listFiles((d, name) -> name.endsWith(".json"));
        if (files == null) {
            return null;
        }
        JSONObject best = null;
        long bestTime = -1L;
        for (File f : files) {
            try {
                JSONObject rec = JSONUtil.readJSONObject(f, StandardCharsets.UTF_8);
                if (StrUtil.isNotBlank(userId) && !userId.equals(rec.getStr("user_id"))) {
                    continue;
                }
                if (StrUtil.isNotBlank(levelId) && !levelId.equals(rec.getStr("level_id"))) {
                    continue;
                }
                long ts = rec.getLong("created_at", 0L);
                if (ts > bestTime) {
                    bestTime = ts;
                    best = rec;
                }
            } catch (Exception ignored) {
                // skip broken file
            }
        }
        return best;
    }

    public long[] writeFirstChunk(String rid, String line) throws Exception {
        synchronized (lock) {
            File dir = recDir();
            if (!dir.exists()) {
                dir.mkdirs();
            }
            byte[] bytes = line.getBytes(StandardCharsets.UTF_8);
            Files.write(ndjsonFile(rid).toPath(), bytes);
            return new long[]{0L, Math.max(0L, bytes.length - 1L)};
        }
    }

    public long[] appendChunk(String rid, String line) throws Exception {
        synchronized (lock) {
            File file = ndjsonFile(rid);
            long size = file.exists() ? file.length() : 0L;
            String prefix = size > 0L ? "\n" : "";
            byte[] prefixBytes = prefix.getBytes(StandardCharsets.UTF_8);
            byte[] lineBytes = line.getBytes(StandardCharsets.UTF_8);
            long start = size + prefixBytes.length;
            long end = start + lineBytes.length - 1L;
            byte[] combined = new byte[prefixBytes.length + lineBytes.length];
            System.arraycopy(prefixBytes, 0, combined, 0, prefixBytes.length);
            System.arraycopy(lineBytes, 0, combined, prefixBytes.length, lineBytes.length);
            Files.write(file.toPath(), combined, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return new long[]{start, end};
        }
    }

    public Map<String, Map<String, Long>> rebuildSeekTable(String rid) {
        Map<String, Map<String, Long>> table = new LinkedHashMap<>();
        File file = ndjsonFile(rid);
        if (!file.isFile()) {
            return table;
        }
        try {
            byte[] all = Files.readAllBytes(file.toPath());
            int offset = 0;
            int idx = 0;
            int start = 0;
            for (int i = 0; i <= all.length; i++) {
                if (i == all.length || all[i] == '\n') {
                    int len = i - start;
                    if (len > 0) {
                        table.put(String.valueOf(idx), Map.of("start", (long) offset, "end", (long) (offset + len - 1)));
                    }
                    offset += len + 1;
                    idx++;
                    start = i + 1;
                }
            }
        } catch (Exception ex) {
            log.warn("重建 seek_table 失败({}): {}", rid, ex.getMessage());
        }
        return table;
    }
}
