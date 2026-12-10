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

/**
 * 外部 JSON 配置文件读取辅助（对应 LaServer_PY 的 CONFIG_DIR 读取逻辑）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConfigFileReader {

    private final LaServerProperties properties;

    public File resolveFile(String filename) {
        if (StrUtil.isBlank(properties.getConfigDir()) || StrUtil.isBlank(filename)) {
            return null;
        }
        return new File(properties.getConfigDir(), filename);
    }

    public boolean exists(String filename) {
        File file = resolveFile(filename);
        return file != null && file.isFile();
    }

    public JSONObject readJsonObject(String filename) {
        File file = resolveFile(filename);
        if (file == null || !file.isFile()) {
            return null;
        }
        try {
            return JSONUtil.readJSONObject(file, StandardCharsets.UTF_8);
        } catch (Exception ex) {
            log.warn("读取配置文件失败: {}", file.getAbsolutePath(), ex);
            return null;
        }
    }

    public String readRawString(String filename) {
        File file = resolveFile(filename);
        if (file == null || !file.isFile()) {
            return null;
        }
        try {
            return Files.readString(file.toPath(), StandardCharsets.UTF_8);
        } catch (Exception ex) {
            log.warn("读取文本文件失败: {}", file.getAbsolutePath(), ex);
            return null;
        }
    }
}
