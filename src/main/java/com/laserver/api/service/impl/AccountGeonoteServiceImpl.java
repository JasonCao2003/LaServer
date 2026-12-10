package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.geonote.GeonoteActionRequest;
import com.laserver.api.dto.geonote.GeonoteCreateRequest;
import com.laserver.api.dto.geonote.GeonoteQueryRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.pojo.User;
import com.laserver.api.service.AccountGeonoteService;
import com.laserver.api.service.UserService;
import com.laserver.api.util.GeonoteStore;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 任务留言/神龛留言服务实现（对应 LaServer_PY account/*geonote*）。
 */
@Service
@RequiredArgsConstructor
public class AccountGeonoteServiceImpl implements AccountGeonoteService {

    private final UserService userService;
    private final GeonoteStore geonoteStore;

    @Override
    public Map<String, Object> getUserGeonotes(GeonoteQueryRequest req) {
        User user = requireUnbannedUser(req);
        return geonoteStore.payload(user.getId(), normalizeLevel(req.resolveLevelId()), req.resolveLimit(100), false);
    }

    @Override
    public Map<String, Object> requestGeonotesForNFriends(GeonoteQueryRequest req) {
        User user = requireUnbannedUser(req);
        return geonoteStore.payload(user.getId(), normalizeLevel(req.resolveLevelId()), req.resolveLimit(50), false);
    }

    @Override
    public Map<String, Object> createGeonote2(GeonoteCreateRequest req) {
        return createInternal(req, false);
    }

    @Override
    public Map<String, Object> createBugReportGeonote(GeonoteCreateRequest req) {
        return createInternal(req, true);
    }

    @Override
    public Map<String, Object> socialGeonote2(GeonoteActionRequest req) {
        User user = requireSessionUser(req);
        Map<String, Object> note = geonoteStore.mutate(
                req.resolveGeonoteId(),
                req.getLiked(),
                req.getVisible(),
                req.getReported(),
                req.getEmojiId(),
                user.getId()
        );
        Object levelId = note != null && note.get("level_id") != null
                ? note.get("level_id")
                : normalizeLevel(req.getLevelId());
        boolean bug = note != null && Boolean.TRUE.equals(note.get("bug"));
        Map<String, Object> body = new LinkedHashMap<>(geonoteStore.payload(user.getId(), levelId, 0, bug));
        body.put("result", "ok");
        return body;
    }

    @Override
    public Map<String, Object> deleteGeonote(GeonoteActionRequest req) {
        User user = requireSessionUser(req);
        geonoteStore.delete(req.resolveGeonoteId(), user.getId(), false);
        return Map.of("result", "ok");
    }

    @Override
    public Map<String, Object> deleteBugReportGeonote(GeonoteActionRequest req) {
        User user = requireSessionUser(req);
        geonoteStore.delete(req.resolveGeonoteId(), user.getId(), true);
        return Map.of("result", "ok");
    }

    @Override
    public Map<String, Object> editMessageGeonote(GeonoteActionRequest req) {
        User user = requireSessionUser(req);
        Map<String, Object> note = geonoteStore.edit(req.resolveGeonoteId(), req.resolveMessage(), user.getId());
        Object levelId = note != null && note.get("level_id") != null
                ? note.get("level_id")
                : normalizeLevel(req.getLevelId());
        boolean bug = note != null && Boolean.TRUE.equals(note.get("bug"));
        Map<String, Object> body = new LinkedHashMap<>(geonoteStore.payload(user.getId(), levelId, 0, bug));
        body.put("result", "ok");
        body.put("geonote", note != null ? note : Map.of());
        return body;
    }

    @Override
    public Map<String, Object> requestNBugReportGeonotes(GeonoteQueryRequest req) {
        User user = requireSessionUser(req);
        return geonoteStore.payload(user.getId(), normalizeLevel(req.resolveLevelId()), req.resolveLimit(50), true);
    }

    private Map<String, Object> createInternal(GeonoteCreateRequest req, boolean bug) {
        User user = requireSessionUser(req);
        Object levelId = req.getLevelId() != null ? req.getLevelId() : 0;
        List<Double> pos = parsePos(req);
        Map<String, Object> note = geonoteStore.create(
                user.getId(),
                req.resolveAuthorName(),
                req.resolveMessage(),
                req.getPoolType(),
                req.getPoolName(),
                levelId,
                req.getLevelHash() != null ? req.getLevelHash() : 0L,
                pos,
                req.getParentGuid() != null ? req.getParentGuid() : 0L,
                GeonoteStore.normalizeVec3(req.getParentRelPos()),
                GeonoteStore.normalizeVec3(req.getCamDir()),
                bug
        );
        if (note == null) {
            return Map.of("result", "error", "geonote", Map.of());
        }
        Map<String, Object> body = new LinkedHashMap<>(geonoteStore.payload(user.getId(), levelId, 0, bug));
        body.put("result", "ok");
        body.put("geonote", note);
        return body;
    }

    private User requireSessionUser(UserSessionRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_params");
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "invalid_session");
        }
        return user;
    }

    private User requireUnbannedUser(UserSessionRequest req) {
        User user = requireSessionUser(req);
        if (user.getIsBanned() != null && user.getIsBanned() != 0L) {
            long now = System.currentTimeMillis() / 1000L;
            long duration = user.getBanDuration() != null ? user.getBanDuration() : 0L;
            long banEnd = user.getBanEndTime() != null ? user.getBanEndTime() : 0L;
            if (duration > 0L) {
                if (now < banEnd) {
                    throw new ApiException(HttpStatus.FORBIDDEN, "user_banned");
                }
                user.setIsBanned(0L);
                user.setBanStartTime(0L);
                user.setBanEndTime(0L);
                userService.updateById(user);
            } else {
                throw new ApiException(HttpStatus.FORBIDDEN, "user_permanently_banned");
            }
        }
        return user;
    }

    private List<Double> parsePos(GeonoteCreateRequest req) {
        if (req.getPos() != null) {
            return GeonoteStore.normalizeVec3(req.getPos());
        }
        if (req.getPosition() != null) {
            return GeonoteStore.normalizeVec3(req.getPosition());
        }
        if (req.getLocation() != null) {
            return GeonoteStore.normalizeVec3(req.getLocation());
        }
        return List.of(
                req.getPosX() != null ? req.getPosX() : 0.0,
                req.getPosY() != null ? req.getPosY() : 0.0,
                req.getPosZ() != null ? req.getPosZ() : 0.0
        );
    }

    private Object normalizeLevel(Object levelId) {
        if (levelId == null || "".equals(String.valueOf(levelId)) || "0".equals(String.valueOf(levelId))) {
            return null;
        }
        return levelId;
    }
}
