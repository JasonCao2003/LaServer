package com.laserver.api.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.laserver.api.dto.socialfeed.SocialFeedActionRequest;
import com.laserver.api.dto.socialfeed.SocialFeedCreateRequest;
import com.laserver.api.dto.socialfeed.SocialFeedQueryRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.pojo.Friendship;
import com.laserver.api.pojo.SocialFeedLike;
import com.laserver.api.pojo.SocialFeedPost;
import com.laserver.api.pojo.User;
import com.laserver.api.service.AccountSocialFeedService;
import com.laserver.api.service.FriendshipService;
import com.laserver.api.service.SocialFeedLikeService;
import com.laserver.api.service.SocialFeedPostService;
import com.laserver.api.service.UserService;
import com.laserver.api.util.SocialFeedExtraStore;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 账号层社交动态服务实现（对应 LaServer_PY account/*social_feed*）。
 */
@Service
@RequiredArgsConstructor
public class AccountSocialFeedServiceImpl implements AccountSocialFeedService {

    private static final long TTL_SECONDS = 1209600L;

    private final UserService userService;
    private final SocialFeedPostService socialFeedPostService;
    private final SocialFeedLikeService socialFeedLikeService;
    private final FriendshipService friendshipService;
    private final SocialFeedExtraStore extraStore;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createSocialFeed(SocialFeedCreateRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())
                || StrUtil.isBlank(req.getPoolType()) || StrUtil.isBlank(req.getPoolName())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing fields");
        }
        User user = requireUser(req.resolveUserId(), req.getSession());

        String fid = IdUtil.fastUUID();
        long now = System.currentTimeMillis() / 1000L;

        SocialFeedPost post = new SocialFeedPost();
        post.setUserId(user.getId());
        post.setSocialFeedId(fid);
        post.setPoolType(req.getPoolType());
        post.setPoolName(req.getPoolName());
        post.setMessage(StrUtil.nullToEmpty(req.getMessage()));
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

        if (req.getExtraData() != null) {
            extraStore.saveExtra(fid, req.getExtraData(), req.getCommentsEnabled(), req.getTags(), req.getIsPrivate());
        }
        return Map.of("result", "success", "social_feed_id", fid);
    }

    @Override
    public Map<String, Object> getUserFeeds(SocialFeedQueryRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            return Map.of("feeds", List.of(), "result", "ok", "total_available_results", 0);
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            return Map.of("feeds", List.of(), "result", "ok", "total_available_results", 0);
        }

        List<String> poolTypes = firstNonEmpty(asStrList(req.getPoolType()), asStrList(req.getPoolTypes()));
        List<String> poolNames = firstNonEmpty(
                firstNonEmpty(asStrList(req.getPoolName()), asStrList(req.getPoolNames())),
                asStrList(req.getLevelId())
        );

        int skip = req.getSkip() != null && req.getSkip() > 0 ? req.getSkip() : 0;
        int batchSize = req.getBatchSize() != null ? Math.max(1, Math.min(req.getBatchSize(), 200)) : 10;
        long now = System.currentTimeMillis() / 1000L;

        List<SocialFeedPost> all = queryActivePosts(poolTypes, poolNames, now);
        int total = all.size();
        int fromIdx = Math.min(skip, total);
        int toIdx = Math.min(fromIdx + batchSize, total);

        List<Map<String, Object>> feeds = new ArrayList<>(toIdx - fromIdx);
        for (int i = fromIdx; i < toIdx; i++) {
            feeds.add(toCompatFeedItem(all.get(i), user.getId(), false));
        }
        return Map.of("feeds", feeds, "result", "ok", "total_available_results", total);
    }

    @Override
    public Map<String, Object> getCuratedFeeds(SocialFeedQueryRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            return emptyCurated();
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            return emptyCurated();
        }

        List<String> poolTypes = firstNonEmpty(asStrList(req.getPoolType()), asStrList(req.getPoolTypes()));
        List<String> poolNames = firstNonEmpty(
                firstNonEmpty(asStrList(req.getPoolName()), asStrList(req.getPoolNames())),
                asStrList(req.getLevelId())
        );
        int nPublic = req.getNPublic() != null ? Math.max(1, Math.min(req.getNPublic(), 200)) : 32;
        int nFriends = req.getNFriends() != null ? Math.max(0, Math.min(req.getNFriends(), 200)) : 32;
        int nRandom = req.getNRandom() != null ? Math.max(0, Math.min(req.getNRandom(), 200)) : 6;

        long now = System.currentTimeMillis() / 1000L;
        List<SocialFeedPost> allPosts = queryActivePosts(poolTypes, poolNames, now);
        int totalAvailable = allPosts.size();

        List<SocialFeedPost> friendPosts = new ArrayList<>();
        List<SocialFeedPost> nonFriendPosts = new ArrayList<>();
        for (SocialFeedPost p : allPosts) {
            if (isFriend(user.getId(), p.getUserId())) {
                friendPosts.add(p);
            } else {
                nonFriendPosts.add(p);
            }
        }

        List<Map<String, Object>> friendsList = new ArrayList<>();
        for (int i = 0; i < Math.min(nFriends, friendPosts.size()); i++) {
            friendsList.add(toCompatFeedItem(friendPosts.get(i), user.getId(), true));
        }

        List<Map<String, Object>> publicList = new ArrayList<>();
        for (int i = 0; i < Math.min(nPublic, allPosts.size()); i++) {
            SocialFeedPost p = allPosts.get(i);
            publicList.add(toCompatFeedItem(p, user.getId(), isFriend(user.getId(), p.getUserId())));
        }

        List<Map<String, Object>> randomList = new ArrayList<>();
        if (nRandom > 0 && !nonFriendPosts.isEmpty()) {
            List<SocialFeedPost> copy = new ArrayList<>(nonFriendPosts);
            Collections.shuffle(copy);
            for (int i = 0; i < Math.min(nRandom, copy.size()); i++) {
                randomList.add(toCompatFeedItem(copy.get(i), user.getId(), false));
            }
        }

        Map<String, Object> innerRing = new LinkedHashMap<>();
        innerRing.put("followed", null);
        innerRing.put("friends", friendsList.isEmpty() ? null : friendsList);
        innerRing.put("local", null);
        innerRing.put("public", publicList);
        innerRing.put("total_available_results", totalAvailable);
        innerRing.put("total_followed", 0);
        innerRing.put("total_friends", friendPosts.size());

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("feeds", publicList);
        resp.put("local", List.of());
        resp.put("random", randomList);
        resp.put("friends", friendsList);
        resp.put("followed", List.of());
        resp.put("total_friends", friendPosts.size());
        resp.put("total_available_results", totalAvailable);
        resp.put("inner_ring", innerRing);
        resp.put("outer_ring", null);
        resp.put("result", "ok");
        return resp;
    }

    @Override
    public Map<String, Object> getSocialFeedReactions(SocialFeedActionRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())
                || StrUtil.isBlank(req.resolveFeedId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required fields");
        }
        requireUser(req.resolveUserId(), req.getSession());
        SocialFeedPost post = findPost(req.resolveFeedId());
        if (post == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Social feed post not found");
        }

        Map<String, Object> reactions = new LinkedHashMap<>();
        reactions.put("score", 0);
        reactions.put("is_poisoned", Boolean.TRUE.equals(post.getIsPoisoned()));
        reactions.put("total_hide_count", zeroIfNull(post.getHideCount()));
        reactions.put("total_like_count", zeroIfNull(post.getLikesCount()));
        reactions.put("total_report_count", zeroIfNull(post.getReportCount()));
        reactions.put("total_attempt_count", zeroIfNull(post.getAttemptCount()));
        reactions.put("total_comment_count", zeroIfNull(post.getCommentsCount()));
        reactions.put("total_succeed_count", zeroIfNull(post.getSucceedCount()));
        reactions.put("total_like_reward_message_id", 0);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("reactions", reactions);
        resp.put("user_reactions", null);
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> socialFeedLike(SocialFeedActionRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())
                || StrUtil.isBlank(req.resolveFeedId()) || req.getLiked() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing fields");
        }
        User user = requireUser(req.resolveUserId(), req.getSession());
        String rawId = req.resolveFeedId();
        SocialFeedPost post = findPost(rawId);
        if (post == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Social feed post not found");
        }

        SocialFeedLike existing = socialFeedLikeService.lambdaQuery()
                .eq(SocialFeedLike::getUserId, user.getId())
                .eq(SocialFeedLike::getSocialFeedId, rawId)
                .one();

        if (Boolean.TRUE.equals(req.getLiked())) {
            if (existing == null) {
                SocialFeedLike like = new SocialFeedLike();
                like.setUserId(user.getId());
                like.setSocialFeedId(rawId);
                like.setCreatedAt(System.currentTimeMillis() / 1000L);
                socialFeedLikeService.save(like);

                post.setLikesCount(zeroIfNull(post.getLikesCount()) + 1L);
                socialFeedPostService.updateById(post);
            }
        } else if (existing != null) {
            socialFeedLikeService.removeById(existing.getId());
            post.setLikesCount(Math.max(0L, zeroIfNull(post.getLikesCount()) - 1L));
            socialFeedPostService.updateById(post);
        }

        return Map.of("result", "ok");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> deleteSocialFeed(SocialFeedActionRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())
                || StrUtil.isBlank(req.resolveFeedId()) || StrUtil.isBlank(req.getAuthorId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing fields");
        }
        User user = requireUser(req.resolveUserId(), req.getSession());
        SocialFeedPost post = findPost(req.resolveFeedId());
        if (post == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Social feed post not found");
        }
        if (!user.getId().equals(post.getUserId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Permission denied");
        }

        socialFeedLikeService.lambdaUpdate()
                .eq(SocialFeedLike::getSocialFeedId, post.getSocialFeedId())
                .remove();
        socialFeedPostService.removeById(post.getId());
        return Map.of("result", "ok");
    }

    private User requireUser(String userId, String session) {
        User user = userService.findByIdAndSession(userId, session);
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session");
        }
        return user;
    }

    private SocialFeedPost findPost(String rawId) {
        String bareId = rawId.split(":")[0];
        SocialFeedPost post = socialFeedPostService.lambdaQuery()
                .eq(SocialFeedPost::getSocialFeedId, bareId)
                .one();
        if (post == null && !bareId.equals(rawId)) {
            post = socialFeedPostService.lambdaQuery()
                    .eq(SocialFeedPost::getSocialFeedId, rawId)
                    .one();
        }
        return post;
    }

    private List<SocialFeedPost> queryActivePosts(List<String> poolTypes, List<String> poolNames, long now) {
        return socialFeedPostService.lambdaQuery()
                .and(w -> w.eq(SocialFeedPost::getExpireAt, 0L).or().gt(SocialFeedPost::getExpireAt, now))
                .in(!poolTypes.isEmpty(), SocialFeedPost::getPoolType, poolTypes)
                .in(!poolNames.isEmpty(), SocialFeedPost::getPoolName, poolNames)
                .orderByDesc(SocialFeedPost::getCreatedAt)
                .list();
    }

    private boolean isFriend(String userId, String friendId) {
        if (StrUtil.isBlank(userId) || StrUtil.isBlank(friendId)) {
            return false;
        }
        return friendshipService.lambdaQuery()
                .eq(Friendship::getStatus, "active")
                .and(w -> w.nested(a -> a.eq(Friendship::getUserId, userId).eq(Friendship::getFriendId, friendId))
                        .or(b -> b.eq(Friendship::getUserId, friendId).eq(Friendship::getFriendId, userId)))
                .count() > 0L;
    }

    private Map<String, Object> toCompatFeedItem(SocialFeedPost post, String viewerId, boolean isFriend) {
        String fid = post.getSocialFeedId();
        Map<String, Object> reactions = new LinkedHashMap<>();
        reactions.put("is_poisoned", Boolean.TRUE.equals(post.getIsPoisoned()));
        reactions.put("total_comment_count", zeroIfNull(post.getCommentsCount()));
        reactions.put("total_hide_count", zeroIfNull(post.getHideCount()));
        reactions.put("total_like_count", zeroIfNull(post.getLikesCount()));
        reactions.put("total_like_reward_message_id", 0);
        reactions.put("total_report_count", zeroIfNull(post.getReportCount()));
        reactions.put("total_reported_comment_count", 0);
        reactions.put("total_super_like_count", 0);
        reactions.put("score", 0);
        reactions.put("total_attempt_count", zeroIfNull(post.getAttemptCount()));
        reactions.put("total_succeed_count", zeroIfNull(post.getSucceedCount()));

        Map<String, Object> item = new LinkedHashMap<>();
        item.put("social_feed_id", fid);
        item.put("user_id", StrUtil.nullToEmpty(post.getUserId()));
        item.put("author_id", StrUtil.nullToEmpty(post.getUserId()));
        item.put("pool_type", StrUtil.nullToEmpty(post.getPoolType()));
        item.put("pool_name", StrUtil.nullToEmpty(post.getPoolName()));
        item.put("create_at", toIso(post.getCreatedAt(), true));
        item.put("expire_at", toIso(post.getExpireAt(), false));
        item.put("message", StrUtil.nullToEmpty(post.getMessage()));
        item.put("reactions", reactions);
        item.put("state", "normal");
        item.put("tags", extraStore.tags(fid, null));
        item.put("extra_data", extraStore.feedExtra(fid));
        item.put("local_creation", StrUtil.isNotBlank(viewerId) && viewerId.equals(post.getUserId()));
        item.put("followed", false);
        item.put("friend", isFriend);
        item.put("comments_enabled", extraStore.commentsEnabled(fid));
        item.put("total_like_count", reactions.get("total_like_count"));
        item.put("total_hide_count", reactions.get("total_hide_count"));
        item.put("total_report_count", reactions.get("total_report_count"));
        item.put("user_reactions", List.of());
        return item;
    }

    private Map<String, Object> emptyCurated() {
        Map<String, Object> innerRing = new LinkedHashMap<>();
        innerRing.put("followed", null);
        innerRing.put("friends", null);
        innerRing.put("local", null);
        innerRing.put("public", List.of());
        innerRing.put("total_available_results", 0);
        innerRing.put("total_followed", 0);
        innerRing.put("total_friends", 0);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("feeds", List.of());
        resp.put("local", List.of());
        resp.put("random", List.of());
        resp.put("friends", List.of());
        resp.put("followed", List.of());
        resp.put("total_friends", 0);
        resp.put("total_available_results", 0);
        resp.put("inner_ring", innerRing);
        resp.put("outer_ring", null);
        resp.put("result", "ok");
        return resp;
    }

    private String toIso(Long ts, boolean withMs) {
        if (ts == null || ts <= 0L) {
            return null;
        }
        String iso = Instant.ofEpochSecond(ts).toString();
        if (withMs) {
            return iso.replace("Z", ".000Z");
        }
        return iso;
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
