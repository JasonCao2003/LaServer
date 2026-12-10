package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.status.StatusUnlockAddRequest;
import com.laserver.api.dto.status.StatusUnlockDeleteRequest;
import com.laserver.api.dto.status.StatusUnlockVo;
import com.laserver.api.exception.ApiException;
import com.laserver.api.converter.StatusUnlockConverter;
import com.laserver.api.pojo.StatusUnlock;
import com.laserver.api.pojo.StatusUnlockDeleted;
import com.laserver.api.pojo.User;
import com.laserver.api.service.StatusService;
import com.laserver.api.service.StatusUnlockDeletedService;
import com.laserver.api.service.StatusUnlockService;
import com.laserver.api.service.UserService;
import com.laserver.api.util.ConfigFileReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 状态解锁服务实现（迁移自 LaServer_PY service/status/*）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatusServiceImpl implements StatusService {

    private final UserService userService;
    private final StatusUnlockService statusUnlockService;
    private final StatusUnlockDeletedService statusUnlockDeletedService;
    private final StatusUnlockConverter statusUnlockConverter;
    private final ConfigFileReader configFileReader;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> addUnlock(StatusUnlockAddRequest req) {
        if (req == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    Map.of("result", Map.of("error", "Request body is empty or not valid JSON")));
        }
        List<String> missing = new ArrayList<>();
        if (req.getUser() == null) missing.add("user");
        if (req.getSession() == null) missing.add("session");
        if (req.getName() == null) missing.add("name");
        if (req.getAck() == null) missing.add("ack");
        if (!missing.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    Map.of("result", Map.of("error", "Missing required parameters: " + String.join(", ", missing))));
        }

        User user = userService.findByIdAndSession(req.getUser(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED,
                    Map.of("result", Map.of("error", "Invalid session or user not found")));
        }

        StatusUnlock existing = statusUnlockService.lambdaQuery()
                .eq(StatusUnlock::getUserId, req.getUser())
                .eq(StatusUnlock::getName, req.getName())
                .one();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "ok");
        List<StatusUnlockVo> updates = new ArrayList<>();

        if (existing != null) {
            body.put("status", "already");
            updates.add(statusUnlockConverter.toVo(existing));
        } else {
            long now = System.currentTimeMillis() / 1000L;
            StatusUnlock entity = new StatusUnlock();
            entity.setUserId(req.getUser());
            entity.setName(req.getName());
            entity.setUnlockType("level");
            entity.setAck(Boolean.TRUE.equals(req.getAck()));
            entity.setUnlockedAt(now);
            statusUnlockService.save(entity);

            statusUnlockDeletedService.lambdaUpdate()
                    .eq(StatusUnlockDeleted::getUserId, req.getUser())
                    .eq(StatusUnlockDeleted::getName, req.getName())
                    .remove();

            updates.add(statusUnlockConverter.toVo(entity));
        }

        body.put("update_status_unlocks", updates);
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> deleteUnlock(StatusUnlockDeleteRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        String name = req != null ? req.getName() : null;

        if (StrUtil.isBlank(userId) || StrUtil.isBlank(session) || StrUtil.isBlank(name)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of(
                    "result", "error",
                    "error", "Missing required parameters: user, session, name"
            ));
        }

        User user = userService.findByIdAndSession(userId, session);
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, Map.of("result", "invalid_session"));
        }

        statusUnlockService.lambdaUpdate()
                .eq(StatusUnlock::getUserId, userId)
                .eq(StatusUnlock::getName, name)
                .remove();

        boolean tombstoneExists = statusUnlockDeletedService.lambdaQuery()
                .eq(StatusUnlockDeleted::getUserId, userId)
                .eq(StatusUnlockDeleted::getName, name)
                .exists();
        if (!tombstoneExists) {
            StatusUnlockDeleted deleted = new StatusUnlockDeleted();
            deleted.setUserId(userId);
            deleted.setName(name);
            deleted.setDeletedAt(System.currentTimeMillis() / 1000L);
            statusUnlockDeletedService.save(deleted);
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("delete_status_unlocks", List.of(name));
        body.put("result", "ok");
        return body;
    }

    @Override
    public Map<String, Object> getUnlocksStatus(UserSessionRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;

        if (StrUtil.isBlank(userId) || StrUtil.isBlank(session)) {
            List<Map<String, Object>> basics = loadBasicStatus();
            return Map.of(
                    "status_unlocks", basics,
                    "status_unlocks_total_count", basics.size()
            );
        }

        User user = userService.findByIdAndSession(userId, session);
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, Map.of("error", "invalid session"));
        }

        Map<String, Map<String, Object>> merged = new LinkedHashMap<>();
        if (shouldAutoFullUnlock(user.getCreatedAt())) {
            for (Map<String, Object> item : loadStatusListFromConfig("kaiquantu.json")) {
                String nm = StrUtil.toStringOrNull(item.get("name"));
                if (StrUtil.isNotBlank(nm)) {
                    merged.put(nm, item);
                }
            }
        }
        for (Map<String, Object> item : loadBasicStatus()) {
            String nm = StrUtil.toStringOrNull(item.get("name"));
            if (StrUtil.isNotBlank(nm)) {
                merged.putIfAbsent(nm, item);
            }
        }

        List<StatusUnlock> rows = statusUnlockService.lambdaQuery()
                .eq(StatusUnlock::getUserId, userId)
                .list();
        for (StatusUnlock row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", row.getName());
            item.put("type", row.getUnlockType());
            item.put("ack", Boolean.TRUE.equals(row.getAck()));
            item.put("unlocked_at", row.getUnlockedAt());
            merged.put(row.getName(), item);
        }

        Set<String> deletedNames = statusUnlockDeletedService.lambdaQuery()
                .eq(StatusUnlockDeleted::getUserId, userId)
                .list()
                .stream()
                .map(StatusUnlockDeleted::getName)
                .collect(Collectors.toSet());
        deletedNames.forEach(merged::remove);

        List<Map<String, Object>> items = new ArrayList<>(merged.values());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status_unlocks", items);
        body.put("status_unlocks_total_count", items.size());
        return body;
    }

    private List<Map<String, Object>> loadBasicStatus() {
        return loadStatusListFromConfig("all_unlock_status.json");
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> loadStatusListFromConfig(String filename) {
        JSONObject obj = configFileReader.readJsonObject(filename);
        if (obj == null) {
            return List.of();
        }
        JSONArray arr = obj.getJSONArray("status_unlocks");
        if (arr == null) {
            return List.of();
        }
        List<Map<String, Object>> result = new ArrayList<>(arr.size());
        for (int i = 0; i < arr.size(); i++) {
            JSONObject entry = arr.getJSONObject(i);
            if (entry != null) {
                result.add(new LinkedHashMap<>((Map<String, Object>) (Map<?, ?>) entry));
            }
        }
        return result;
    }

    private boolean shouldAutoFullUnlock(Long createdAt) {
        JSONObject cfg = configFileReader.readJsonObject("full_unlock.json");
        if (cfg == null) {
            return false;
        }
        boolean enabled = cfg.getBool("enabled", false);
        long since = cfg.getLong("since", 0L);
        long ts = createdAt != null ? createdAt : 0L;
        return enabled && ts >= since;
    }
}
