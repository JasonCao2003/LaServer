package com.laserver.api.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import com.laserver.api.dto.socialfeed.SocialFeedActionRequest;
import com.laserver.api.dto.socialfeed.SocialFeedCreateRequest;
import com.laserver.api.dto.socialfeed.SocialFeedGetByIdsRequest;
import com.laserver.api.dto.socialfeed.SocialFeedQueryRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.pojo.SocialFeedLike;
import com.laserver.api.pojo.SocialFeedPost;
import com.laserver.api.pojo.User;
import com.laserver.api.pojo.UserCurrency;
import com.laserver.api.service.SocialFeedLikeService;
import com.laserver.api.service.SocialFeedPostService;
import com.laserver.api.service.SocialFeedService;
import com.laserver.api.service.UserCurrencyService;
import com.laserver.api.service.UserService;
import com.laserver.api.util.SocialFeedExtraStore;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 社交动态 Service 层实现（对应 LaServer_PY service/social_feed/*）。
 */
@Service
@RequiredArgsConstructor
public class SocialFeedServiceImpl implements SocialFeedService {

    private static final long TTL_SECONDS = 1209600L;
    private static final long SUPER_LIKE_COST = 3L;
    private static final String NIL_ID = "00000000-0000-0000-0000-000000000000";

    private final UserService userService;
    private final UserCurrencyService userCurrencyService;
    private final SocialFeedPostService socialFeedPostService;
    private final SocialFeedLikeService socialFeedLikeService;
    private final SocialFeedExtraStore extraStore;

    @Override
    public Map<String, Object> getCuratedFeed(SocialFeedQueryRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        Map<String, Object> area = req != null && req.getSearchArea() != null ? req.getSearchArea() : Map.of();

        List<String> poolTypes = firstNonEmpty(
                asStrList(area.get("pool_types")),
                req != null ? firstNonEmpty(asStrList(req.getPoolTypes()), asStrList(req.getPoolType())) : List.of()
        );
        List<String> poolNames = firstNonEmpty(
                asStrList(area.get("pool_name")),
                req != null ? asStrList(req.getPoolName()) : List.of()
        );
        if (poolNames.isEmpty()) {
            poolNames = firstNonEmpty(
                    asStrList(area.get("level_id")),
                    req != null ? asStrList(req.getLevelId()) : List.of()
            );
        }

        int rawLimit = req != null && req.getBatchSize() != null ? req.getBatchSize()
                : (req != null && req.getCount() != null ? req.getCount() : 64);
        int limit = Math.max(1, Math.min(rawLimit, 200));

        User me = (StrUtil.isNotBlank(userId) && StrUtil.isNotBlank(session))
                ? userService.findByIdAndSession(userId, session)
                : null;
        String meId = me != null ? me.getId() : null;

        long now = System.currentTimeMillis() / 1000L;
        List<SocialFeedPost> posts = socialFeedPostService.lambdaQuery()
                .gt(SocialFeedPost::getExpireAt, now)
                .in(!poolTypes.isEmpty(), SocialFeedPost::getPoolType, poolTypes)
                .in(!poolNames.isEmpty(), SocialFeedPost::getPoolName, poolNames)
                .orderByDesc(SocialFeedPost::getCreatedAt)
                .last("LIMIT " + limit)
                .list();

        extraStore.rememberQuery(userId, session, poolTypes, poolNames, posts.size());

        List<Map<String, Object>> publicList = new ArrayList<>(posts.size());
        for (SocialFeedPost p : posts) {
            publicList.add(toV2FeedItem(p, meId));
        }

        Map<String, Object> innerRing = new LinkedHashMap<>();
        innerRing.put("followed", null);
        innerRing.put("friends", null);
        innerRing.put("local", null);
        innerRing.put("public", publicList);
        innerRing.put("total_available_results", publicList.size());
        innerRing.put("total_followed", 0);
        innerRing.put("total_friends", 0);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("inner_ring", innerRing);
        resp.put("outer_ring", null);
        return resp;
    }

    @Override
    public Map<String, Object> getUserFeedsV1(SocialFeedQueryRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        List<String> poolTypes = req != null
                ? firstNonEmpty(asStrList(req.getPoolType()), asStrList(req.getPoolTypes()))
                : List.of();
        List<String> poolNames = req != null
                ? firstNonEmpty(asStrList(req.getPoolName()), asStrList(req.getPoolNames()))
                : List.of();
        int skip = req != null && req.getSkip() != null && req.getSkip() > 0 ? req.getSkip() : 0;
        int batchSize = req != null && req.getBatchSize() != null
                ? Math.max(1, Math.min(req.getBatchSize(), 200))
                : 20;

        long now = System.currentTimeMillis() / 1000L;
        List<SocialFeedPost> posts = socialFeedPostService.lambdaQuery()
                .gt(SocialFeedPost::getExpireAt, now)
                .in(!poolTypes.isEmpty(), SocialFeedPost::getPoolType, poolTypes)
                .in(!poolNames.isEmpty(), SocialFeedPost::getPoolName, poolNames)
                .orderByDesc(SocialFeedPost::getCreatedAt)
                .last("LIMIT " + batchSize + " OFFSET " + skip)
                .list();

        extraStore.rememberQuery(userId, session, poolTypes, poolNames, posts.size());

        List<Map<String, Object>> feeds = new ArrayList<>(posts.size());
        for (SocialFeedPost p : posts) {
            feeds.add(toV1FeedItem(p));
        }
        return Map.of("feeds", feeds);
    }

    @Override
    public Map<String, Object> getByIdsV1(SocialFeedGetByIdsRequest req) {
        List<String> wanted = req != null ? req.resolveIds() : List.of();
        if (wanted.isEmpty()) {
            return Map.of("feeds", List.of(), "result", "ok");
        }

        boolean hasReal = wanted.stream().anyMatch(w -> !NIL_ID.equals(w.split(":")[0]));
        if (!hasReal) {
            List<SocialFeedPost> posts = fallbackPoolFeeds(req, wanted.size());
            if (posts.isEmpty()) {
                posts = fallbackRecentLocalFeeds(req, wanted.size());
            }
            List<Map<String, Object>> feeds = new ArrayList<>();
            for (int i = 0; i < Math.min(wanted.size(), posts.size()); i++) {
                feeds.add(toV1FeedItem(posts.get(i)));
            }
            return Map.of("feeds", feeds, "result", "ok");
        }

        List<String> fids = new ArrayList<>();
        Map<String, String> viaRes = new LinkedHashMap<>();
        for (String w : wanted) {
            String base = w.split(":")[0];
            fids.add(base);
            String mapped = extraStore.findFeedIdByResourceId(base);
            if (StrUtil.isNotBlank(mapped)) {
                viaRes.put(w, mapped);
            }
        }
        Set<String> lookup = new LinkedHashSet<>(fids);
        lookup.addAll(viaRes.values());

        List<SocialFeedPost> posts = socialFeedPostService.lambdaQuery()
                .in(SocialFeedPost::getSocialFeedId, lookup)
                .list();
        Map<String, SocialFeedPost> byId = new LinkedHashMap<>();
        for (SocialFeedPost p : posts) {
            byId.put(p.getSocialFeedId(), p);
        }

        List<Map<String, Object>> feeds = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (String w : wanted) {
            String base = w.split(":")[0];
            SocialFeedPost p = byId.get(base);
            if (p == null && viaRes.containsKey(w)) {
                p = byId.get(viaRes.get(w));
            }
            if (p != null && seen.add(p.getSocialFeedId())) {
                feeds.add(toV1FeedItem(p));
            }
        }
        return Map.of("feeds", feeds, "result", "ok");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> socialFeedCreate(SocialFeedCreateRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        if (StrUtil.isBlank(req.getPoolType()) || StrUtil.isBlank(req.getPoolName())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing fields");
        }
        User user = requireUser(req.resolveUserId(), req.getSession());

        String fid = IdUtil.fastUUID();
        String message = StrUtil.nullToEmpty(req.getMessage());
        long now = System.currentTimeMillis() / 1000L;

        SocialFeedPost post = new SocialFeedPost();
        post.setUserId(user.getId());
        post.setSocialFeedId(fid);
        post.setPoolType(req.getPoolType());
        post.setPoolName(req.getPoolName());
        post.setMessage(message);
        post.setCreatedAt(now);
        post.setExpireAt(now + TTL_SECONDS);
        post.setLikesCount(0L);
        post.setCommentsCount(0L);
        post.setReportCount(0L);
        post.setHideCount(0L);
        post.setAttemptCount(0L);
        post.setSucceedCount(0L);
        post.setIsPoisoned(false);
        socialFeedPostService.save(post);

        String publicId = toPublicId(fid, message);
        if (req.getExtraData() != null) {
            extraStore.saveExtra(publicId, req.getExtraData(), req.getCommentsEnabled(), req.getTags(), req.getIsPrivate());
        }
        return Map.of("result", "success", "social_feed_id", publicId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> socialFeedHide(SocialFeedActionRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        requireUser(req.resolveUserId(), req.getSession());

        String fid = req.resolveFeedId().split(":")[0];
        if (StrUtil.isNotBlank(fid)) {
            SocialFeedPost post = socialFeedPostService.lambdaQuery()
                    .eq(SocialFeedPost::getSocialFeedId, fid)
                    .one();
            if (post != null) {
                post.setHideCount(zeroIfNull(post.getHideCount()) + 1L);
                socialFeedPostService.updateById(post);
            }
        }
        return Map.of("result", "");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> like(SocialFeedActionRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        User user = requireUser(req.resolveUserId(), req.getSession());
        String fid = req.resolveFeedId().split(":")[0];

        SocialFeedPost post = socialFeedPostService.lambdaQuery()
                .eq(SocialFeedPost::getSocialFeedId, fid)
                .one();
        SocialFeedLike existing = socialFeedLikeService.lambdaQuery()
                .eq(SocialFeedLike::getUserId, user.getId())
                .eq(SocialFeedLike::getSocialFeedId, fid)
                .one();

        if (Boolean.TRUE.equals(req.getLiked())) {
            if (existing == null) {
                SocialFeedLike like = new SocialFeedLike();
                like.setUserId(user.getId());
                like.setSocialFeedId(fid);
                like.setCreatedAt(System.currentTimeMillis() / 1000L);
                socialFeedLikeService.save(like);
                if (post != null) {
                    post.setLikesCount(zeroIfNull(post.getLikesCount()) + 1L);
                    socialFeedPostService.updateById(post);
                }
            }
        } else if (existing != null) {
            socialFeedLikeService.removeById(existing.getId());
            if (post != null) {
                post.setLikesCount(Math.max(0L, zeroIfNull(post.getLikesCount()) - 1L));
                socialFeedPostService.updateById(post);
            }
        }
        return Map.of("result", "created");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> socialFeedSuperLike(SocialFeedActionRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        User user = requireUser(req.resolveUserId(), req.getSession());
        String fid = req.resolveFeedId().split(":")[0];
        UserCurrency cur = userCurrencyService.ensureUserCurrency(user.getId());

        if (Boolean.TRUE.equals(req.getSuperLiked())) {
            long currentCandles = cur.getCandles() != null ? cur.getCandles() : 0L;
            cur.setCandles(Math.max(0L, currentCandles - SUPER_LIKE_COST));
            cur.setUpdatedAt(LocalDateTime.now());
            userCurrencyService.updateById(cur);

            SocialFeedLike existing = socialFeedLikeService.lambdaQuery()
                    .eq(SocialFeedLike::getUserId, user.getId())
                    .eq(SocialFeedLike::getSocialFeedId, fid)
                    .one();
            if (existing == null) {
                SocialFeedLike like = new SocialFeedLike();
                like.setUserId(user.getId());
                like.setSocialFeedId(fid);
                like.setCreatedAt(System.currentTimeMillis() / 1000L);
                socialFeedLikeService.save(like);
            }
            SocialFeedPost post = socialFeedPostService.lambdaQuery()
                    .eq(SocialFeedPost::getSocialFeedId, fid)
                    .one();
            if (post != null) {
                post.setLikesCount(zeroIfNull(post.getLikesCount()) + 1L);
                socialFeedPostService.updateById(post);
            }
        }

        return Map.of(
                "result", "success",
                "update_currency", Map.of("candles", cur.getCandles() != null ? cur.getCandles() : 0L)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> socialFeedDelete(SocialFeedActionRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        requireUser(req.resolveUserId(), req.getSession());

        String fid = req.resolveFeedId().split(":")[0];
        SocialFeedPost post = socialFeedPostService.lambdaQuery()
                .eq(SocialFeedPost::getSocialFeedId, fid)
                .one();
        if (post != null) {
            socialFeedLikeService.lambdaUpdate()
                    .eq(SocialFeedLike::getSocialFeedId, fid)
                    .remove();
            socialFeedPostService.removeById(post.getId());
        }
        return Map.of("result", "ok");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> socialFeedEdit(SocialFeedActionRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String rawId = req != null ? req.resolveFeedId() : "";
        String fid = rawId.contains(":") ? rawId.split(":")[0] : rawId;
        long now = System.currentTimeMillis() / 1000L;

        SocialFeedPost post = StrUtil.isNotBlank(fid)
                ? socialFeedPostService.lambdaQuery().eq(SocialFeedPost::getSocialFeedId, fid).one()
                : null;

        if (post == null) {
            String newFid = looksLikeUuid(fid) ? fid : IdUtil.fastUUID();
            post = new SocialFeedPost();
            post.setUserId(StrUtil.blankToDefault(userId, ""));
            post.setSocialFeedId(newFid);
            post.setPoolType(req != null ? StrUtil.blankToDefault(req.getPoolType(), "MessageBoat") : "MessageBoat");
            post.setPoolName(req != null ? StrUtil.blankToDefault(req.getPoolName(), "CandleSpace") : "CandleSpace");
            post.setMessage(req != null ? StrUtil.nullToEmpty(req.getMessage()) : "");
            post.setCreatedAt(now);
            post.setExpireAt(now + TTL_SECONDS);
            post.setLikesCount(0L);
            post.setCommentsCount(0L);
            post.setReportCount(0L);
            post.setHideCount(0L);
            post.setAttemptCount(0L);
            post.setSucceedCount(0L);
            post.setIsPoisoned(false);
            socialFeedPostService.save(post);
        } else {
            if (req != null && req.getMessage() != null) {
                post.setMessage(req.getMessage());
            }
            if (req != null && StrUtil.isNotBlank(req.getPoolType())) {
                post.setPoolType(req.getPoolType());
            }
            if (req != null && StrUtil.isNotBlank(req.getPoolName())) {
                post.setPoolName(req.getPoolName());
            }
            post.setExpireAt(now + TTL_SECONDS);
            socialFeedPostService.updateById(post);
        }

        if (req != null && req.getExtraData() != null) {
            Map<String, Object> merged = new LinkedHashMap<>(extraStore.feedExtra(post.getSocialFeedId()));
            merged.putAll(req.getExtraData());
            extraStore.saveExtra(post.getSocialFeedId(), merged, req.getCommentsEnabled(), req.getTags(), req.getIsPrivate());
        }

        return Map.of("result", "success", "social_feed_id", toPublicId(post.getSocialFeedId(), post.getMessage()));
    }

    @Override
    public Map<String, Object> socialFeedGetReactions(SocialFeedActionRequest req) {
        String fid = req != null ? req.resolveFeedId().split(":")[0] : "";
        SocialFeedPost post = StrUtil.isNotBlank(fid)
                ? socialFeedPostService.lambdaQuery().eq(SocialFeedPost::getSocialFeedId, fid).one()
                : null;
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("reactions", buildReactions(post));
        resp.put("user_reactions", null);
        return resp;
    }

    @Override
    public Map<String, Object> socialFeedComments(SocialFeedActionRequest req) {
        return Map.of("comments", List.of(), "local", List.of());
    }

    @Override
    public Map<String, Object> socialFeedReport(SocialFeedActionRequest req) {
        return Map.of("result", "");
    }

    @Override
    public Map<String, Object> socialFeedGetPenpals() {
        return Map.of("penpals", List.of());
    }

    @Override
    public Map<String, Object> socialFeedGetPenpalById(SocialFeedActionRequest req) {
        return Map.of("feeds", List.of(), "result", "ok");
    }

    private List<SocialFeedPost> fallbackPoolFeeds(SocialFeedGetByIdsRequest req, int wantCount) {
        SocialFeedExtraStore.RecentQuery rq = extraStore.recallQuery(
                req != null ? req.resolveUserId() : null,
                req != null ? req.getSession() : null,
                wantCount
        );
        if (rq == null || (rq.poolTypes().isEmpty() && rq.poolNames().isEmpty())) {
            return List.of();
        }
        int n = Math.max(1, Math.min(wantCount, 10));
        long now = System.currentTimeMillis() / 1000L;
        return socialFeedPostService.lambdaQuery()
                .gt(SocialFeedPost::getExpireAt, now)
                .in(!rq.poolTypes().isEmpty(), SocialFeedPost::getPoolType, rq.poolTypes())
                .in(!rq.poolNames().isEmpty(), SocialFeedPost::getPoolName, rq.poolNames())
                .orderByDesc(SocialFeedPost::getCreatedAt)
                .last("LIMIT " + n)
                .list();
    }

    private List<SocialFeedPost> fallbackRecentLocalFeeds(SocialFeedGetByIdsRequest req, int wantCount) {
        String userId = req != null ? req.resolveUserId() : null;
        int n = Math.max(1, Math.min(wantCount, 10));
        long now = System.currentTimeMillis() / 1000L;
        return socialFeedPostService.lambdaQuery()
                .gt(SocialFeedPost::getExpireAt, now)
                .eq(StrUtil.isNotBlank(userId), SocialFeedPost::getUserId, userId)
                .orderByDesc(SocialFeedPost::getCreatedAt)
                .last("LIMIT " + n)
                .list();
    }

    private Map<String, Object> toV1FeedItem(SocialFeedPost post) {
        String fid = post.getSocialFeedId();
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("comments_enabled", extraStore.commentsEnabled(fid));
        item.put("create_at", zeroIfNull(post.getCreatedAt()) * 1000L);
        item.put("expire_at", zeroIfNull(post.getExpireAt()) * 1000L);
        item.put("extra_data", extraStore.feedExtra(fid));
        item.put("message", StrUtil.nullToEmpty(post.getMessage()));
        item.put("pool_name", StrUtil.nullToEmpty(post.getPoolName()));
        item.put("pool_type", StrUtil.nullToEmpty(post.getPoolType()));
        item.put("reactions", buildReactions(post));
        item.put("social_feed_id", toPublicId(fid, post.getMessage()));
        item.put("state", "normal");
        item.put("tags", extraStore.tags(fid, List.of()));
        item.put("user_id", StrUtil.nullToEmpty(post.getUserId()));
        return item;
    }

    private Map<String, Object> toV2FeedItem(SocialFeedPost post, String meId) {
        String fid = post.getSocialFeedId();
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("comments_enabled", extraStore.commentsEnabled(fid));
        item.put("create_at", toIso(post.getCreatedAt()));
        item.put("expire_at", toIso(post.getExpireAt()));
        item.put("extra_data", extraStore.feedExtra(fid));
        item.put("followed", false);
        item.put("friend", false);
        item.put("local_creation", StrUtil.isNotBlank(meId) && meId.equals(post.getUserId()));
        item.put("message", StrUtil.nullToEmpty(post.getMessage()));
        item.put("pool_name", StrUtil.nullToEmpty(post.getPoolName()));
        item.put("pool_type", StrUtil.nullToEmpty(post.getPoolType()));
        item.put("reactions", buildReactions(post));
        item.put("social_feed_id", toPublicId(fid, post.getMessage()));
        item.put("state", "normal");
        item.put("tags", extraStore.tags(fid, List.of()));
        item.put("user_id", StrUtil.nullToEmpty(post.getUserId()));
        return item;
    }

    private Map<String, Object> buildReactions(SocialFeedPost post) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("is_poisoned", post != null && Boolean.TRUE.equals(post.getIsPoisoned()));
        r.put("total_comment_count", post != null ? zeroIfNull(post.getCommentsCount()) : 0L);
        r.put("total_hide_count", post != null ? zeroIfNull(post.getHideCount()) : 0L);
        r.put("total_like_count", post != null ? zeroIfNull(post.getLikesCount()) : 0L);
        r.put("total_like_reward_message_id", 0);
        r.put("total_report_count", post != null ? zeroIfNull(post.getReportCount()) : 0L);
        r.put("total_reported_comment_count", 0);
        r.put("total_super_like_count", 0);
        return r;
    }

    private User requireUser(String userId, String session) {
        User user = userService.findByIdAndSession(userId, session);
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session");
        }
        return user;
    }

    private String toPublicId(String fid, String message) {
        if (StrUtil.isBlank(fid) || fid.contains(":")) {
            return StrUtil.nullToEmpty(fid);
        }
        String suffix = SecureUtil.md5(fid + StrUtil.nullToEmpty(message)).substring(0, 8);
        return fid + ":" + suffix;
    }

    private String toIso(Long ts) {
        if (ts == null || ts <= 0L) {
            return "1970-01-01T00:00:00.000Z";
        }
        return Instant.ofEpochSecond(ts).toString().replace("Z", ".000Z");
    }

    private boolean looksLikeUuid(String s) {
        return s != null && s.length() == 36 && !NIL_ID.equals(s) && s.chars().filter(c -> c == '-').count() == 4;
    }

    private List<String> asStrList(Object raw) {
        List<String> out = new ArrayList<>();
        if (raw instanceof String s && !s.isEmpty()) {
            out.add(s);
        } else if (raw instanceof List<?> list) {
            for (Object item : list) {
                if (item instanceof String s && !s.isEmpty()) {
                    out.add(s);
                }
            }
        }
        return out;
    }

    private List<String> firstNonEmpty(List<String> primary, List<String> fallback) {
        return primary != null && !primary.isEmpty() ? primary : fallback;
    }

    private long zeroIfNull(Long v) {
        return v != null ? v : 0L;
    }
}
