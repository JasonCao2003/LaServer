package com.laserver.api.util;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.laserver.api.pojo.FriendStatus;
import com.laserver.api.pojo.Friendship;
import com.laserver.api.pojo.User;
import com.laserver.api.pojo.UserOutfit;
import com.laserver.api.service.FriendStatusService;
import com.laserver.api.service.FriendshipService;
// import com.laserver.api.service.UserOutfitService;
import com.laserver.api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 好友条目构建与关系维护辅助（对应 LaServer_PY friend_helper.py）。
 */
@Component
@RequiredArgsConstructor
public class FriendEntryHelper {

    public static final int NAMING_HINT_ID = 1;
    public static final List<Integer> DEFAULT_ABILITIES = List.of(1, 2, 9, 10, 19);

    private final UserService userService;
    private final FriendshipService friendshipService;
    private final FriendStatusService friendStatusService;
    // private final UserOutfitService userOutfitService;

    public List<Integer> parseIntList(String raw) {
        if (StrUtil.isBlank(raw)) {
            return new ArrayList<>();
        }
        try {
            JSONArray arr = JSONUtil.parseArray(raw);
            List<Integer> out = new ArrayList<>(arr.size());
            for (int i = 0; i < arr.size(); i++) {
                Integer v = arr.getInt(i);
                if (v != null) {
                    out.add(v);
                }
            }
            return out;
        } catch (Exception ex) {
            return new ArrayList<>();
        }
    }

    public void clearHint(FriendStatus fs, int hintId) {
        if (fs == null) {
            return;
        }
        List<Integer> hints = parseIntList(fs.getHints());
        if (hints.removeIf(h -> h == hintId)) {
            fs.setHints(JSONUtil.toJsonStr(hints));
        }
    }

    public String formatIsoTimestamp(Long unixSeconds, LocalDateTime fallbackDt) {
        if (unixSeconds != null && unixSeconds > 0L) {
            return Instant.ofEpochSecond(unixSeconds).toString();
        }
        if (fallbackDt != null) {
            return fallbackDt.toInstant(ZoneOffset.UTC).toString();
        }
        return Instant.now().toString();
    }

    public Map<String, Object> compactFriendEntry(FriendStatus fs, boolean includeNickname) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("abilities", parseIntList(fs.getAbilities()));
        entry.put("created_at", formatIsoTimestamp(fs.getWhenCreated(), fs.getCreatedAt()));
        entry.put("friend_id", fs.getFriendId());
        entry.put("hints", parseIntList(fs.getHints()));
        entry.put("last_seen_outfit", null);
        if (includeNickname) {
            entry.put("nickname", StrUtil.nullToEmpty(fs.getNickname()));
        }
        entry.put("soft_deleted", Boolean.TRUE.equals(fs.getLocalSoftDeleted()) ? true : null);
        entry.put("they_soft_deleted", null);
        return entry;
    }

    public Map<String, Object> buildFriendEntry(String userId, String friendId, Friendship friendship,
                                                FriendStatus fs, UserOutfit outfit) {
        if (StrUtil.isBlank(friendId)) {
            return null;
        }
        boolean blocked = friendship != null && "blocked".equals(friendship.getStatus());
        Friendship reverse = friendshipService.lambdaQuery()
                .eq(Friendship::getUserId, friendId)
                .eq(Friendship::getFriendId, userId)
                .one();
        boolean theyBlocked = reverse != null && "blocked".equals(reverse.getStatus());

        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("friend_id", friendId);
        entry.put("user_id", friendId);
        entry.put("relationship", "friend");
        entry.put("status", friendship != null ? friendship.getStatus() : "active");
        entry.put("nickname", fs != null ? StrUtil.nullToEmpty(fs.getNickname()) : "");
        entry.put("abilities", fs != null ? parseIntList(fs.getAbilities()) : DEFAULT_ABILITIES);
        entry.put("hints", fs != null ? parseIntList(fs.getHints()) : List.of());
        entry.put("level", fs != null && fs.getLevel() != null ? fs.getLevel() : 1L);
        entry.put("given", fs != null && fs.getGiven() != null ? fs.getGiven() : 0L);
        entry.put("recvd", fs != null && fs.getRecvd() != null ? fs.getRecvd() : 0L);
        entry.put("when_created", fs != null && fs.getWhenCreated() != null ? fs.getWhenCreated() : (System.currentTimeMillis() / 1000L));
        entry.put("created_at", fs != null ? formatIsoTimestamp(fs.getWhenCreated(), fs.getCreatedAt()) : Instant.now().toString());
        entry.put("blocked", blocked);
        entry.put("local_blocked", theyBlocked);
        entry.put("they_blocked", theyBlocked);
        entry.put("soft_deleted", fs != null && Boolean.TRUE.equals(fs.getLocalSoftDeleted()) ? true : null);
        entry.put("they_soft_deleted", null);
        entry.put("last_seen_outfit", outfit != null ? serializeOutfit(outfit) : null);
        entry.put("player_badge_type", fs != null && fs.getPlayerBadgeType() != null ? fs.getPlayerBadgeType() : -1L);
        entry.put("attitude", fs != null ? StrUtil.blankToDefault(fs.getAttitude(), "0") : "0");
        return entry;
    }

    public User ensurePlaceholderUser(String targetId) {
        if (StrUtil.isBlank(targetId)) {
            return null;
        }
        User existing = userService.getById(targetId);
        if (existing != null) {
            return existing;
        }
        User placeholder = new User();
        placeholder.setId(targetId);
        placeholder.setDevice("Placeholder");
        placeholder.setDeviceIdentifier(IdUtil.fastSimpleUUID());
        placeholder.setSession("");
        placeholder.setRecoveryToken("");
        placeholder.setPlatform("");
        placeholder.setIsAuthorized(1L);
        placeholder.setIsBanned(0L);
        placeholder.setRemark("PLACEHOLDER");
        placeholder.setCreatedAt(System.currentTimeMillis() / 1000L);
        userService.save(placeholder);
        return placeholder;
    }

    public void ensureRelationship(String userId, String friendId, boolean allowPlaceholder) {
        if (StrUtil.isBlank(userId) || StrUtil.isBlank(friendId) || userId.equals(friendId)) {
            return;
        }
        if (allowPlaceholder) {
            ensurePlaceholderUser(friendId);
        }
        ensureOneDirection(userId, friendId);
        ensureOneDirection(friendId, userId);
    }

    private void ensureOneDirection(String uid, String fid) {
        Friendship fs = friendshipService.lambdaQuery()
                .eq(Friendship::getUserId, uid)
                .eq(Friendship::getFriendId, fid)
                .one();
        if (fs == null) {
            fs = new Friendship();
            fs.setUserId(uid);
            fs.setFriendId(fid);
            fs.setStatus("active");
            fs.setCreatedAt(LocalDateTime.now());
            fs.setUpdatedAt(LocalDateTime.now());
            friendshipService.save(fs);
        } else if ("pending".equals(fs.getStatus())) {
            fs.setStatus("active");
            fs.setUpdatedAt(LocalDateTime.now());
            friendshipService.updateById(fs);
        }

        FriendStatus status = friendStatusService.lambdaQuery()
                .eq(FriendStatus::getUserId, uid)
                .eq(FriendStatus::getFriendId, fid)
                .one();
        if (status == null) {
            long now = System.currentTimeMillis() / 1000L;
            status = new FriendStatus();
            status.setUserId(uid);
            status.setFriendId(fid);
            status.setGiven(0L);
            status.setRecvd(0L);
            status.setNickname("");
            status.setWhenCreated(now);
            status.setLevel(1L);
            status.setAbilities(JSONUtil.toJsonStr(DEFAULT_ABILITIES));
            status.setHints("[]");
            status.setOutfit("{}");
            status.setPlayerBadgeType(-1L);
            status.setLocalSoftDeleted(false);
            status.setAttitude("0");
            status.setCreatedAt(LocalDateTime.now());
            status.setUpdatedAt(LocalDateTime.now());
            friendStatusService.save(status);
        }
    }

    private Map<String, Object> serializeOutfit(UserOutfit o) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("wing", part(o.getWingTex(), o.getWingPat(), o.getWingMask(), o.getWingId()));
        map.put("voice", o.getVoice());
        map.put("seed", o.getSeed());
        map.put("scale", o.getScale());
        map.put("refreshversion", o.getRefreshversion());
        map.put("prop", part(o.getPropTex(), o.getPropPat(), o.getPropMask(), o.getPropId()));
        map.put("neck", part(o.getNeckTex(), o.getNeckPat(), o.getNeckMask(), o.getNeckId()));
        map.put("mask", part(o.getMaskTex(), o.getMaskPat(), o.getMaskMask(), o.getMaskId()));
        map.put("horn", part(o.getHornTex(), o.getHornPat(), o.getHornMask(), o.getHornId()));
        map.put("height", o.getHeight());
        map.put("hat", part(o.getHatTex(), o.getHatPat(), o.getHatMask(), o.getHatId()));
        map.put("hair", part(o.getHairTex(), o.getHairPat(), o.getHairMask(), o.getHairId()));
        map.put("feet", part(o.getFeetTex(), o.getFeetPat(), o.getFeetMask(), o.getFeetId()));
        map.put("face", part(o.getFaceTex(), o.getFacePat(), o.getFaceMask(), o.getFaceId()));
        map.put("body", part(o.getBodyTex(), o.getBodyPat(), o.getBodyMask(), o.getBodyId()));
        map.put("attitude", StrUtil.blankToDefault(o.getAttitude(), "0"));
        map.put("arms", Map.of("id", o.getArmsId() != null ? o.getArmsId() : 0L));
        return map;
    }

    private Map<String, Object> part(Long tex, Long pat, Long mask, Long id) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("tex", tex != null ? tex : 0L);
        m.put("pat", pat != null ? pat : 0L);
        m.put("mask", mask != null ? mask : 0L);
        m.put("id", id != null ? id : 0L);
        return m;
    }
}
