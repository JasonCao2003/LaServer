package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.relationship.BoatFollowRequest;
import com.laserver.api.dto.relationship.ClaimFreeGiftRequest;
import com.laserver.api.dto.relationship.SendFreeGiftRequest;
import com.laserver.api.dto.relationship.UpdateConstellationPagesRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.pojo.BoatFollow;
import com.laserver.api.pojo.ConstellationFriendPage;
import com.laserver.api.pojo.FollowRelationship;
import com.laserver.api.pojo.FreeGift;
import com.laserver.api.pojo.User;
import com.laserver.api.pojo.UserCurrency;
import com.laserver.api.service.BoatFollowService;
import com.laserver.api.service.ConstellationFriendPageService;
import com.laserver.api.service.FollowRelationshipService;
import com.laserver.api.service.FreeGiftService;
import com.laserver.api.service.RelationshipService;
import com.laserver.api.service.UserCurrencyService;
import com.laserver.api.service.UserService;
import com.laserver.api.util.FriendEntryHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 社交关系服务实现（迁移自 LaServer_PY service/relationship/*）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RelationshipServiceImpl implements RelationshipService {

    private static final int MAX_CONSTELLATION_PAGES = 64;
    private static final String ZERO_ID = "000000000000000000000000";

    private final UserService userService;
    private final FollowRelationshipService followRelationshipService;
    private final ConstellationFriendPageService constellationFriendPageService;
    private final FreeGiftService freeGiftService;
    private final UserCurrencyService userCurrencyService;
    private final BoatFollowService boatFollowService;
    private final FriendEntryHelper friendEntryHelper;

    @Override
    public Map<String, Object> getAllFriendGist() {
        return Map.of("get_all_friend_gist", List.of());
    }

    @Override
    public Map<String, Object> getFollowerCount(UserSessionRequest req) {
        User user = requireStrictSession(req);
        long count = followRelationshipService.lambdaQuery()
                .eq(FollowRelationship::getFollowingId, user.getId())
                .eq(FollowRelationship::getStatus, "active")
                .count();
        return Map.of("count", count);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateFriendConstellationPages(UpdateConstellationPagesRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())
                || req.getPages() == null) {
            return constellationBody(List.of(), "invalid", "error");
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            return constellationBody(List.of(), "invalid", "error");
        }

        long now = System.currentTimeMillis() / 1000L;
        int count = Math.min(req.getPages().size(), MAX_CONSTELLATION_PAGES);
        for (int pageIdx = 0; pageIdx < count; pageIdx++) {
            Map<String, Object> pageObj = req.getPages().get(pageIdx);
            final long pIdx = pageIdx;
            constellationFriendPageService.lambdaUpdate()
                    .eq(ConstellationFriendPage::getUserId, user.getId())
                    .eq(ConstellationFriendPage::getPageIndex, pIdx)
                    .remove();

            if (pageObj != null && pageObj.get("friends") instanceof List<?> friends) {
                for (Object itemObj : friends) {
                    if (!(itemObj instanceof Map<?, ?> item)) {
                        continue;
                    }
                    String fid = item.get("friend_id") != null ? String.valueOf(item.get("friend_id")).trim() : "";
                    if (fid.isEmpty()) {
                        continue;
                    }
                    long nodeIdx = parseLong(item.get("constellation_node_index"), 0L);
                    ConstellationFriendPage row = new ConstellationFriendPage();
                    row.setUserId(user.getId());
                    row.setPageIndex(pIdx);
                    row.setFriendId(fid);
                    row.setConstellationNodeIndex(nodeIdx);
                    row.setCreatedAt(now);
                    row.setUpdatedAt(now);
                    constellationFriendPageService.save(row);
                }
            }
        }

        List<Map<String, Object>> pages = loadConstellationPages(user.getId(), count);
        return constellationBody(pages, "ok", "ok");
    }

    @Override
    public Map<String, Object> getPendingFreeGifts(UserSessionRequest req) {
        User user = requireStrictSession(req);
        long now = System.currentTimeMillis() / 1000L;

        List<Map<String, Object>> sent = freeGiftService.lambdaQuery()
                .eq(FreeGift::getSenderId, user.getId())
                .eq(FreeGift::getReceived, false)
                .list()
                .stream()
                .filter(g -> g.getExpiresAt() == null || g.getExpiresAt() >= now)
                .map(this::toSentGiftEntry)
                .toList();

        List<Map<String, Object>> recvd = freeGiftService.lambdaQuery()
                .eq(FreeGift::getReceiverId, user.getId())
                .eq(FreeGift::getReceived, false)
                .list()
                .stream()
                .filter(g -> g.getExpiresAt() == null || g.getExpiresAt() >= now)
                .map(this::toRecvdGiftEntry)
                .toList();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("set_sent_free_gifts", sent);
        body.put("set_recvd_free_gifts", recvd);
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> sendFreeGift(SendFreeGiftRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        String rawTarget = req != null ? req.resolveTarget() : null;
        if (StrUtil.isBlank(userId) || StrUtil.isBlank(session) || StrUtil.isBlank(rawTarget)) {
            return Map.of("result", "invalid");
        }
        User user = userService.findByIdAndSession(userId, session);
        if (user == null) {
            return Map.of("result", "invalid");
        }

        String targetId = rawTarget.split(":")[0].trim();
        if (targetId.isEmpty() || targetId.equals(user.getId())) {
            return Map.of("result", "invalid");
        }
        friendEntryHelper.ensurePlaceholderUser(targetId);

        String giftType = StrUtil.blankToDefault(req.getGiftType(), "gift_heart_wax");
        long now = System.currentTimeMillis() / 1000L;
        long numericGiftId = ThreadLocalRandom.current().nextLong(100_000_000L, 999_999_999L);

        FreeGift gift = new FreeGift();
        gift.setSenderId(user.getId());
        gift.setReceiverId(targetId);
        gift.setGiftType(giftType);
        gift.setGiftId(String.valueOf(numericGiftId));
        gift.setSentAt(now);
        gift.setReceived(false);
        gift.setExpiresAt(now + 7L * 86400L);
        gift.setCreatedAt(LocalDateTime.now());
        freeGiftService.save(gift);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "ok");
        body.put("sent_free_gift", toSentGiftEntry(gift));
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> claimFreeGift(ClaimFreeGiftRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        if (StrUtil.isBlank(userId) || StrUtil.isBlank(session)
                || (req.getGiftId() == null && StrUtil.isBlank(req.getFromId()))) {
            return Map.of("result", "invalid");
        }
        User user = userService.findByIdAndSession(userId, session);
        if (user == null) {
            return Map.of("result", "invalid");
        }

        FreeGift gift = null;
        if (req.getGiftId() != null) {
            gift = freeGiftService.lambdaQuery()
                    .eq(FreeGift::getReceiverId, user.getId())
                    .eq(FreeGift::getGiftId, String.valueOf(req.getGiftId()))
                    .one();
        }
        if (gift == null && StrUtil.isNotBlank(req.getFromId())) {
            String fromBase = req.getFromId().split(":")[0].trim();
            gift = freeGiftService.lambdaQuery()
                    .eq(FreeGift::getReceiverId, user.getId())
                    .eq(FreeGift::getSenderId, fromBase)
                    .eq(FreeGift::getReceived, false)
                    .last("LIMIT 1")
                    .one();
        }
        if (gift == null) {
            return Map.of("result", "invalid");
        }

        UserCurrency cur = userCurrencyService.ensureUserCurrency(user.getId());
        if (!Boolean.TRUE.equals(gift.getReceived())) {
            gift.setReceived(true);
            gift.setReceivedAt(System.currentTimeMillis() / 1000L);
            freeGiftService.updateById(gift);

            String[] reward = resolveGiftReward(gift.getGiftType());
            long amount = Long.parseLong(reward[1]);
            switch (reward[0]) {
                case "heart" -> cur.setHeart((cur.getHeart() != null ? cur.getHeart() : 0L) + amount);
                case "candles" -> cur.setCandles((cur.getCandles() != null ? cur.getCandles() : 0L) + amount);
                default -> cur.setHeartWax((cur.getHeartWax() != null ? cur.getHeartWax() : 0L) + amount);
            }
            cur.setUpdatedAt(LocalDateTime.now());
            userCurrencyService.updateById(cur);
        }

        long pendingCount = freeGiftService.lambdaQuery()
                .eq(FreeGift::getReceiverId, user.getId())
                .eq(FreeGift::getReceived, false)
                .count();
        long claimedId = parseLong(gift.getGiftId(), 0L);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "ok");
        body.put("update_currency", userCurrencyService.buildCurrencyMap(cur));
        body.put("delete_claimed_free_gift", claimedId > 0L ? claimedId : gift.getGiftId());
        body.put("get_buffs", List.of());
        body.put("get_buffs_sign", "");
        body.put("set_app_badge_number", pendingCount);
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> relationshipAddFollow(BoatFollowRequest req) {
        User user = requireStrictSession(req);
        if (StrUtil.isBlank(req.getCreator())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("result", "error"));
        }
        String creatorBase = req.getCreator().split(":")[0].trim();
        String nick = StrUtil.nullToEmpty(req.getNickname());
        String lastMod = Instant.now().toString();

        BoatFollow existing = boatFollowService.getByKey(user.getId(), creatorBase);
        if (existing == null) {
            BoatFollow bf = new BoatFollow();
            bf.setUserId(user.getId());
            bf.setCreator(creatorBase);
            bf.setNickname(nick);
            bf.setLastModified(lastMod);
            boatFollowService.save(bf);
        } else {
            existing.setNickname(nick);
            existing.setLastModified(lastMod);
            boatFollowService.updateByKey(existing);
        }

        FollowRelationship rel = followRelationshipService.lambdaQuery()
                .eq(FollowRelationship::getFollowerId, user.getId())
                .eq(FollowRelationship::getFollowingId, creatorBase)
                .one();
        if (rel == null) {
            rel = new FollowRelationship();
            rel.setFollowerId(user.getId());
            rel.setFollowingId(creatorBase);
            rel.setStatus("active");
            rel.setCreatedAt(LocalDateTime.now());
            followRelationshipService.save(rel);
        }

        return Map.of("result", "ok", "follower", followerPayload(user.getId(), creatorBase, lastMod, nick));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> relationshipSetFollowName(BoatFollowRequest req) {
        User user = requireStrictSession(req);
        String creatorBase = StrUtil.nullToEmpty(req.getCreator()).split(":")[0].trim();
        String nick = StrUtil.nullToEmpty(req.getNickname());
        String lastMod = Instant.now().toString();

        BoatFollow existing = boatFollowService.getByKey(user.getId(), creatorBase);
        if (existing != null) {
            existing.setNickname(nick);
            existing.setLastModified(lastMod);
            boatFollowService.updateByKey(existing);
        }
        return Map.of("result", "ok", "follower", followerPayload(user.getId(), creatorBase, lastMod, nick));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> relationshipDeleteFollow(BoatFollowRequest req) {
        User user = requireStrictSession(req);
        String creatorBase = StrUtil.nullToEmpty(req.getCreator()).split(":")[0].trim();
        boolean removedBoat = boatFollowService.removeByKey(user.getId(), creatorBase);
        boolean removedRel = followRelationshipService.lambdaUpdate()
                .eq(FollowRelationship::getFollowerId, user.getId())
                .eq(FollowRelationship::getFollowingId, creatorBase)
                .remove();
        return Map.of("number_deleted", (removedBoat || removedRel) ? 1 : 0);
    }

    private User requireStrictSession(UserSessionRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        if (StrUtil.isBlank(userId) || StrUtil.isBlank(session)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        User user = userService.findByIdAndSession(userId, session);
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session or user not found");
        }
        return user;
    }

    private List<Map<String, Object>> loadConstellationPages(String userId, int minPages) {
        List<ConstellationFriendPage> rows = constellationFriendPageService.lambdaQuery()
                .eq(ConstellationFriendPage::getUserId, userId)
                .orderByAsc(ConstellationFriendPage::getPageIndex)
                .orderByAsc(ConstellationFriendPage::getConstellationNodeIndex)
                .list();
        Map<Integer, List<Map<String, Object>>> byPage = new LinkedHashMap<>();
        int maxPage = minPages - 1;
        for (ConstellationFriendPage row : rows) {
            int pIdx = row.getPageIndex() != null ? row.getPageIndex().intValue() : 0;
            maxPage = Math.max(maxPage, pIdx);
            byPage.computeIfAbsent(pIdx, k -> new ArrayList<>()).add(Map.of(
                    "friend_id", row.getFriendId(),
                    "constellation_node_index", row.getConstellationNodeIndex() != null ? row.getConstellationNodeIndex() : 0L
            ));
        }
        List<Map<String, Object>> pages = new ArrayList<>();
        for (int i = 0; i <= maxPage; i++) {
            Map<String, Object> page = new LinkedHashMap<>();
            page.put("name", "");
            page.put("page_index", i);
            page.put("friends", byPage.getOrDefault(i, List.of()));
            pages.add(page);
        }
        return pages;
    }

    private Map<String, Object> constellationBody(List<Map<String, Object>> pages, String result, String status) {
        int totalFriends = pages.stream()
                .mapToInt(p -> p.get("friends") instanceof List<?> list ? list.size() : 0)
                .sum();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("res", "ok");
        body.put("result", result);
        body.put("status", status);
        body.put("constellation_friend_pages", pages);
        body.put("pages", pages);
        body.put("total_pages", pages.size());
        body.put("total_friends", totalFriends);
        return body;
    }

    private Map<String, Object> toSentGiftEntry(FreeGift g) {
        String[] reward = resolveGiftReward(g.getGiftType());
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("currency_count", Long.parseLong(reward[1]));
        map.put("currency_type", reward[0]);
        map.put("gift_id", parseLong(g.getGiftId(), 0L));
        map.put("recvd", Boolean.TRUE.equals(g.getReceived()));
        map.put("to_id", g.getReceiverId());
        map.put("type", g.getGiftType());
        return map;
    }

    private Map<String, Object> toRecvdGiftEntry(FreeGift g) {
        String[] reward = resolveGiftReward(g.getGiftType());
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("from_id", g.getSenderId());
        map.put("gift_id", parseLong(g.getGiftId(), 0L));
        map.put("recvd", Boolean.TRUE.equals(g.getReceived()));
        map.put("to_currency_count", Long.parseLong(reward[1]));
        map.put("to_currency_type", reward[0]);
        map.put("type", g.getGiftType());
        return map;
    }

    private String[] resolveGiftReward(String giftType) {
        if ("gift_heart".equals(giftType)) {
            return new String[]{"heart", "1"};
        }
        if ("gift_candle".equals(giftType)) {
            return new String[]{"candles", "1"};
        }
        return new String[]{"heart_wax", "1"};
    }

    private Map<String, Object> followerPayload(String follower, String creator, String lastModified, String nickname) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", ZERO_ID);
        map.put("follower", follower);
        map.put("creator", creator);
        map.put("last_modified", lastModified);
        map.put("nickname", nickname);
        return map;
    }

    private long parseLong(Object val, long defaultVal) {
        if (val == null) {
            return defaultVal;
        }
        if (val instanceof Number num) {
            return num.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(val).trim());
        } catch (NumberFormatException ex) {
            return defaultVal;
        }
    }
}
