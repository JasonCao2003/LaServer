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
import java.util.List;
import java.util.Map;

/**
 * 共享空间物品摆放持久化存储（对应 LaServer_PY service/stage/store.py）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StageStore {

    private final LaServerProperties properties;
    private final Object lock = new Object();

    private File stageDir() {
        File base = StrUtil.isNotBlank(properties.getConfigDir())
                ? new File(properties.getConfigDir()).getParentFile()
                : new File("data");
        return new File(new File(base != null ? base : new File("."), "instance"), "stage");
    }

    public String safeKey(String stageId) {
        if (StrUtil.isBlank(stageId)) {
            return "";
        }
        return StrUtil.subPre(stageId.replaceAll("[^0-9A-Za-z_.:-]", ""), 128);
    }

    private File stageFile(String stageId, String owner) {
        String key = safeKey(stageId);
        if (StrUtil.isNotBlank(owner)) {
            key = key + "@" + safeKey(owner);
        }
        return new File(stageDir(), key + ".json");
    }

    public JSONObject load(String stageId, String owner) {
        if (StrUtil.isBlank(safeKey(stageId))) {
            return new JSONObject();
        }
        List<File> candidates = new ArrayList<>();
        if (StrUtil.isNotBlank(owner)) {
            candidates.add(stageFile(stageId, owner));
        }
        candidates.add(stageFile(stageId, null));

        synchronized (lock) {
            for (File f : candidates) {
                if (f.isFile()) {
                    try {
                        return JSONUtil.readJSONObject(f, StandardCharsets.UTF_8);
                    } catch (Exception ex) {
                        log.warn("stage 读取失败({}): {}", f.getName(), ex.getMessage());
                    }
                }
            }
        }
        return new JSONObject();
    }

    public void save(String stageId, JSONObject record, String owner) {
        if (StrUtil.isBlank(safeKey(stageId)) || record == null) {
            return;
        }
        synchronized (lock) {
            try {
                File dir = stageDir();
                if (!dir.exists() && !dir.mkdirs()) {
                    return;
                }
                Files.writeString(stageFile(stageId, owner).toPath(), record.toString(), StandardCharsets.UTF_8);
            } catch (Exception ex) {
                log.warn("stage 保存失败({}): {}", stageId, ex.getMessage());
            }
        }
    }

    public long setProps(String stageId, List<Map<String, Object>> propsList,
                         String levelId, String userId, Long sequence) {
        String owner = StrUtil.nullToEmpty(userId);
        JSONObject old = load(stageId, owner);
        long seq = sequence != null && sequence > 0L ? sequence : old.getLong("sequence", 0L) + 1L;

        JSONObject rec = new JSONObject(old);
        rec.set("props", propsList != null ? propsList : new JSONArray());
        rec.set("sequence", seq);
        rec.set("level_id", StrUtil.blankToDefault(levelId, old.getStr("level_id", "")));
        rec.set("user_id", StrUtil.blankToDefault(owner, old.getStr("user_id", "")));
        rec.set("updated_at", System.currentTimeMillis() / 1000L);
        save(stageId, rec, owner);
        return seq;
    }
}
