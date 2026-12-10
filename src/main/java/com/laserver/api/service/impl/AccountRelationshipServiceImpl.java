package com.laserver.api.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.relationship.CreateInviteRequest;
import com.laserver.api.dto.relationship.FriendPageQueryRequest;
import com.laserver.api.dto.relationship.InviteTokenRequest;
import com.laserver.api.dto.relationship.MaxCountRequest;
import com.laserver.api.dto.relationship.RemoveRelationshipHintRequest;
import com.laserver.api.dto.relationship.SetFriendBlockRequest;
import com.laserver.api.dto.relationship.SetFriendNameRequest;
import com.laserver.api.dto.relationship.VerifyInviteCodeRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.pojo.ConstellationFriendPage;
import com.laserver.api.pojo.ExternalAccountFriend;
import com.laserver.api.pojo.FriendStatus;
import com.laserver.api.pojo.Friendship;
import com.laserver.api.pojo.Invite;
import com.laserver.api.pojo.SerendipityMatch;
import com.laserver.api.pojo.TrustActivityDef;
import com.laserver.api.pojo.TrustGroupDef;
import com.laserver.api.pojo.User;
import com.laserver.api.pojo.UserOutfit;
import com.laserver.api.pojo.UserTrustGroup;
import com.laserver.api.service.AccountRelationshipService;
import com.laserver.api.service.ConstellationFriendPageService;
import com.laserver.api.service.ExternalAccountFriendService;
import com.laserver.api.service.FriendStatusService;
import com.laserver.api.service.FriendshipService;
import com.laserver.api.service.InviteService;
import com.laserver.api.service.SerendipityMatchService;
import com.laserver.api.service.TrustActivityDefService;
import com.laserver.api.service.TrustGroupDefService;
import com.laserver.api.service.UserOutfitService;
import com.laserver.api.service.UserService;
import com.laserver.api.service.UserTrustGroupService;
import com.laserver.api.util.ConfigFileReader;
import com.laserver.api.util.FriendEntryHelper;
import com.laserver.api.util.LegacyClientCompat;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 账号好友、邀请码与信任关系服务实现（迁移自 LaServer_PY account 社交相关接口）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountRelationshipServiceImpl implements AccountRelationshipService {

    private static final String CROCKFORD_ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Pattern INVITE_CODE_PATTERN = Pattern.compile("^[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{4}$");
    private static final long INVITE_EXPIRY_SECONDS = 7L * 24L * 3600L;

    private final UserService userService;
    private final FriendshipService friendshipService;
    private final FriendStatusService friendStatusService;
    private final UserOutfitService userOutfitService;
    private final ExternalAccountFriendService externalAccountFriendService;
    private final SerendipityMatchService serendipityMatchService;
    private final InviteService inviteService;
    private final TrustGroupDefService trustGroupDefService;
    private final UserTrustGroupService userTrustGroupService;
    private final TrustActivityDefService trustActivityDefService;
    private final ConstellationFriendPageService constellationFriendPageService;
    private final FriendEntryHelper friendEntryHelper;
    private final ConfigFileReader configFileReader;

    @Override
    public Map<String, Object> getBlockedFriends(FriendPageQueryRequest req) {
        User user = requireStrictSession(req);
        int pageMax = req.getPageMax() != null && req.getPageMax() > 0 ? req.getPageMax() : 150;
        int pageOffset = req.getPageOffset() != null && req.getPageOffset() >= 0 ? req.getPageOffset() : 0;

        List<Friendship> allBlocked = friendshipService.lambdaQuery()
                .eq(Friendship::getUserId, user.getId())
                .eq(Friendship::getStatus, "blocked")
                .orderByDesc(Friendship::getUpdatedAt)
                .list();

        int total = allBlocked.size();
        int toIdx = Math.min(total, pageOffset + pageMax);
        List<Friendship> pageRows = pageOffset < total ? allBlocked.subList(pageOffset, toIdx) : List.of();

        List<Map<String, Object>> friends = new ArrayList<>();
        for (Friendship fsRow : pageRows) {
            FriendStatus status = friendStatusService.lambdaQuery()
                    .eq(FriendStatus::getUserId, user.getId())
                    .eq(FriendStatus::getFriendId, fsRow.getFriendId())
                    .one();
            UserOutfit outfit = userOutfitService.lambdaQuery()
                    .eq(UserOutfit::getUserId, fsRow.getFriendId())
                    .one();
            Map<String, Object> entry = friendEntryHelper.buildFriendEntry(
                    user.getId(), fsRow.getFriendId(), fsRow, status, outfit);
            if (entry != null) {
                entry.put("blocked", true);
                entry.put("local_blocked", false);
                friends.add(entry);
            }
        }

        int consumed = pageOffset + friends.size();
        int pageNext = consumed < total ? consumed : -1;
        int pagePrev = pageOffset > 0 ? Math.max(0, pageOffset - pageMax) : -1;

        Map<String, Object> wrapper = new LinkedHashMap<>();
        wrapper.put("friends", friends);
        wrapper.put("page_next", pageNext);
        wrapper.put("page_prev", pagePrev);
        return Map.of("set_blocked_friends", wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> setFriendName(SetFriendNameRequest req) {
        if (req == null || req.getUser() == null || req.getSession() == null
                || req.getFriend() == null || req.getName() == null) {
            return Map.of("result", "missing_parameters");
        }
        User user = userService.findByIdAndSession(req.getUser(), req.getSession());
        if (user == null) {
            return Map.of("result", "unauthorized");
        }

        FriendStatus fs = friendStatusService.lambdaQuery()
                .eq(FriendStatus::getUserId, user.getId())
                .eq(FriendStatus::getFriendId, req.getFriend())
                .one();
        if (fs == null) {
            friendEntryHelper.ensureRelationship(user.getId(), req.getFriend(), true);
            fs = friendStatusService.lambdaQuery()
                    .eq(FriendStatus::getUserId, user.getId())
                    .eq(FriendStatus::getFriendId, req.getFriend())
                    .one();
        }
        if (fs == null) {
            return Map.of("result", "friend_not_found");
        }

        fs.setNickname(StrUtil.subPre(req.getName(), 100));
        if (friendEntryHelper.parseIntList(fs.getAbilities()).isEmpty()) {
            fs.setAbilities(JSONUtil.toJsonStr(FriendEntryHelper.DEFAULT_ABILITIES));
        }
        friendEntryHelper.clearHint(fs, FriendEntryHelper.NAMING_HINT_ID);
        fs.setLocalSoftDeleted(false);
        fs.setUpdatedAt(LocalDateTime.now());
        friendStatusService.updateById(fs);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", true);
        body.put("update_friends", List.of(friendEntryHelper.compactFriendEntry(fs, true)));
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> setFriendBlock(SetFriendBlockRequest req) {
        if (req == null || req.getUser() == null || req.getSession() == null
                || req.getFriend() == null || req.getBlocked() == null) {
            return Map.of("result", "missing_parameters");
        }
        User user = userService.findByIdAndSession(req.getUser(), req.getSession());
        if (user == null) {
            return Map.of("result", "unauthorized");
        }

        boolean blocked = Boolean.TRUE.equals(req.getBlocked());
        String newStatus = blocked ? "blocked" : "active";
        Friendship friendship = friendshipService.lambdaQuery()
                .eq(Friendship::getUserId, user.getId())
                .eq(Friendship::getFriendId, req.getFriend())
                .one();
        if (friendship == null) {
            friendship = new Friendship();
            friendship.setUserId(user.getId());
            friendship.setFriendId(req.getFriend());
            friendship.setStatus(newStatus);
            friendship.setCreatedAt(LocalDateTime.now());
            friendship.setUpdatedAt(LocalDateTime.now());
            friendshipService.save(friendship);
        } else {
            friendship.setStatus(newStatus);
            friendship.setUpdatedAt(LocalDateTime.now());
            friendshipService.updateById(friendship);
        }

        FriendStatus fs = friendStatusService.lambdaQuery()
                .eq(FriendStatus::getUserId, user.getId())
                .eq(FriendStatus::getFriendId, req.getFriend())
                .one();
        Map<String, Object> entry;
        if (fs != null) {
            entry = friendEntryHelper.compactFriendEntry(fs, true);
        } else {
            entry = new LinkedHashMap<>();
            entry.put("abilities", List.of());
            entry.put("created_at", null);
            entry.put("friend_id", req.getFriend());
            entry.put("hints", List.of());
            entry.put("last_seen_outfit", null);
            entry.put("nickname", "");
            entry.put("soft_deleted", null);
            entry.put("they_soft_deleted", null);
        }
        entry.put("blocked", blocked);
        entry.put("local_blocked", false);
        Friendship reverse = friendshipService.lambdaQuery()
                .eq(Friendship::getUserId, req.getFriend())
                .eq(Friendship::getFriendId, user.getId())
                .one();
        entry.put("they_blocked", reverse != null && "blocked".equals(reverse.getStatus()));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", true);
        body.put("update_friends", List.of(entry));
        return body;
    }

    @Override
    public Map<String, Object> getExternalFriends(MaxCountRequest req) {
        User user = requireStrictSession(req);
        int maxCount = req.getMaxCount() != null && req.getMaxCount() > 0 ? req.getMaxCount() : 64;

        List<ExternalAccountFriend> rows = externalAccountFriendService.lambdaQuery()
                .eq(ExternalAccountFriend::getUserId, user.getId())
                .last("LIMIT " + maxCount)
                .list();
        List<Map<String, Object>> list = new ArrayList<>();
        for (ExternalAccountFriend f : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("external_account_id", f.getExternalAccountId());
            item.put("platform", f.getExternalPlatform());
            item.put("nickname", f.getFriendNickname());
            item.put("is_connected", Boolean.TRUE.equals(f.getIsConnected()));
            if (StrUtil.isNotBlank(f.getFriendAvatar())) {
                item.put("avatar", f.getFriendAvatar());
            }
            if (Boolean.TRUE.equals(f.getIsConnected()) && f.getConnectedAt() != null) {
                item.put("connected_at", f.getConnectedAt());
            }
            if (StrUtil.isNotBlank(f.getFriendUserId())) {
                item.put("game_user_id", f.getFriendUserId());
            }
            list.add(item);
        }
        return Map.of("external_account_friends", list);
    }

    @Override
    public Map<String, Object> getSerendipity(MaxCountRequest req) {
        User user = requireStrictSession(req);
        int maxCount = req.getMaxCount() != null && req.getMaxCount() > 0 ? req.getMaxCount() : 4;
        long now = System.currentTimeMillis() / 1000L;

        List<SerendipityMatch> matches = serendipityMatchService.lambdaQuery()
                .eq(SerendipityMatch::getUserId, user.getId())
                .eq(SerendipityMatch::getStatus, "active")
                .and(w -> w.isNull(SerendipityMatch::getExpiresAt).or().gt(SerendipityMatch::getExpiresAt, now))
                .orderByDesc(SerendipityMatch::getMatchScore)
                .last("LIMIT " + maxCount)
                .list();

        List<Map<String, Object>> result = new ArrayList<>();
        for (SerendipityMatch m : matches) {
            User matchedUser = userService.getById(m.getMatchedUserId());
            if (matchedUser == null) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("match_id", m.getId());
            item.put("matched_user_id", m.getMatchedUserId());
            item.put("matched_user_nickname", StrUtil.blankToDefault(matchedUser.getDeviceName(), ""));
            item.put("match_type", m.getMatchType());
            item.put("match_score", m.getMatchScore());
            item.put("matched_at", m.getMatchedAt());
            item.put("status", m.getStatus());
            if (m.getExpiresAt() != null) {
                item.put("expires_at", m.getExpiresAt());
            }
            result.add(item);
        }
        return Map.of("serendipity_matches", result);
    }

    @Override
    public Map<String, Object> getRelationshipAbilities(UserSessionRequest req, HttpServletRequest request) {
        if (req == null || req.getUser() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required fields");
        }
        List<Map<String, Object>> defs = loadRelationshipDefs();
        if (defs.isEmpty()) {
            defs = List.of(buildFallbackHugDef());
        } else {
            int[] ver = LegacyClientCompat.parseUaVersion(request.getHeader("User-Agent"));
            defs = filterRelationshipDefsForVersion(defs, ver);
            if (defs.isEmpty()) {
                defs = List.of(buildFallbackHugDef());
            }
        }
        return Map.of("relationship_defs", defs);
    }

    @Override
    public Map<String, Object> getInvites(UserSessionRequest req) {
        User user = requireStrictSession(req);
        List<Map<String, Object>> invites = inviteService.lambdaQuery()
                .eq(Invite::getInviterUserId, user.getId())
                .list()
                .stream()
                .map(inv -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("inviter_user_id", inv.getInviterUserId());
                    m.put("token_id", inv.getTokenId());
                    m.put("nickname", inv.getNickname());
                    m.put("friend_id", inv.getFriendId());
                    m.put("created", inv.getCreated());
                    return m;
                })
                .toList();
        return Map.of("invites", invites);
    }

    @Override
    public Map<String, Object> getOnlineFriends(UserSessionRequest req) {
        User user = requireStrictSession(req);
        List<Friendship> friendships = friendshipService.lambdaQuery()
                .eq(Friendship::getUserId, user.getId())
                .eq(Friendship::getStatus, "active")
                .list();

        List<String> onlineFriends = new ArrayList<>();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("online_friends", onlineFriends);
        body.put("refresh_online_friends", 30);
        body.put("total_online", onlineFriends.size());
        body.put("total_friends", friendships.size());
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getFriendStatues(FriendPageQueryRequest req) {
        User user = requireStrictSession(req);
        int maxFriends = req.getMax() != null && req.getMax() > 0 ? req.getMax() : 150;

        Set<String> removedIds = new LinkedHashSet<>();
        friendshipService.lambdaQuery()
                .eq(Friendship::getUserId, user.getId())
                .eq(Friendship::getStatus, "removed")
                .list()
                .forEach(f -> removedIds.add(f.getFriendId()));
        friendshipService.lambdaQuery()
                .eq(Friendship::getFriendId, user.getId())
                .eq(Friendship::getStatus, "removed")
                .list()
                .forEach(f -> removedIds.add(f.getUserId()));

        List<FriendStatus> statuses = friendStatusService.lambdaQuery()
                .eq(FriendStatus::getUserId, user.getId())
                .orderByDesc(FriendStatus::getWhenCreated)
                .last("LIMIT " + maxFriends)
                .list();

        List<Map<String, Object>> friendStatues = new ArrayList<>();
        for (FriendStatus fs : statuses) {
            if (removedIds.contains(fs.getFriendId())) {
                continue;
            }
            Friendship friendship = friendshipService.lambdaQuery()
                    .eq(Friendship::getUserId, user.getId())
                    .eq(Friendship::getFriendId, fs.getFriendId())
                    .one();
            UserOutfit outfit = userOutfitService.lambdaQuery()
                    .eq(UserOutfit::getUserId, fs.getFriendId())
                    .one();
            Map<String, Object> entry = friendEntryHelper.buildFriendEntry(
                    user.getId(), fs.getFriendId(), friendship, fs, outfit);
            if (entry != null) {
                friendStatues.add(entry);
            }
        }

        List<ConstellationFriendPage> pageRows = constellationFriendPageService.lambdaQuery()
                .eq(ConstellationFriendPage::getUserId, user.getId())
                .orderByAsc(ConstellationFriendPage::getPageIndex)
                .orderByAsc(ConstellationFriendPage::getConstellationNodeIndex)
                .list();
        Map<Integer, List<Map<String, Object>>> byPage = new LinkedHashMap<>();
        int maxPage = -1;
        for (ConstellationFriendPage row : pageRows) {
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

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("set_friend_statues", friendStatues);
        body.put("constellation_friend_pages", pages);
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getFriends(FriendPageQueryRequest req) {
        User user = requireStrictSession(req);
        int pageMax = req.getPageMax() != null && req.getPageMax() > 0 ? req.getPageMax() : 50;
        int pageOffset = req.getPageOffset() != null && req.getPageOffset() >= 0 ? req.getPageOffset() : 0;

        if (req.getPlayers() != null) {
            for (String pid : req.getPlayers()) {
                if (StrUtil.isNotBlank(pid) && !pid.trim().equals(user.getId())) {
                    friendEntryHelper.ensureRelationship(user.getId(), pid.trim(), true);
                }
            }
        }

        List<Friendship> allActive = friendshipService.lambdaQuery()
                .eq(Friendship::getUserId, user.getId())
                .eq(Friendship::getStatus, "active")
                .orderByDesc(Friendship::getUpdatedAt)
                .list();

        int total = allActive.size();
        int toIdx = Math.min(total, pageOffset + pageMax);
        List<Friendship> pageRows = pageOffset < total ? allActive.subList(pageOffset, toIdx) : List.of();

        List<Map<String, Object>> friends = new ArrayList<>();
        for (Friendship fsRow : pageRows) {
            FriendStatus status = friendStatusService.lambdaQuery()
                    .eq(FriendStatus::getUserId, user.getId())
                    .eq(FriendStatus::getFriendId, fsRow.getFriendId())
                    .one();
            UserOutfit outfit = userOutfitService.lambdaQuery()
                    .eq(UserOutfit::getUserId, fsRow.getFriendId())
                    .one();
            Map<String, Object> entry = friendEntryHelper.buildFriendEntry(
                    user.getId(), fsRow.getFriendId(), fsRow, status, outfit);
            if (entry != null) {
                friends.add(entry);
            }
        }

        int consumed = pageOffset + friends.size();
        int pageNext = consumed < total ? consumed : -1;
        int pagePrev = pageOffset > 0 ? Math.max(0, pageOffset - pageMax) : -1;

        Map<String, Object> wrapper = new LinkedHashMap<>();
        wrapper.put("friends", friends);
        wrapper.put("page_next", pageNext);
        wrapper.put("page_prev", pagePrev);
        return Map.of("set_friends", wrapper);
    }

    @Override
    public Map<String, Object> getTrustTierDefs() {
        return Map.of("get_trust_tier_defs", List.of());
    }

    @Override
    public Map<String, Object> getTrustGroupDefs(UserSessionRequest req) {
        User user = requireStrictSession(req);
        List<UserTrustGroup> userGroups = userTrustGroupService.lambdaQuery()
                .eq(UserTrustGroup::getUserId, user.getId())
                .eq(UserTrustGroup::getIsActive, true)
                .list();

        List<Map<String, Object>> defs = new ArrayList<>();
        for (UserTrustGroup utg : userGroups) {
            TrustGroupDef groupDef = trustGroupDefService.lambdaQuery()
                    .eq(TrustGroupDef::getGroupId, utg.getGroupId())
                    .eq(TrustGroupDef::getIsActive, true)
                    .one();
            if (groupDef == null) {
                continue;
            }
            long memberCount = userTrustGroupService.lambdaQuery()
                    .eq(UserTrustGroup::getGroupId, groupDef.getGroupId())
                    .eq(UserTrustGroup::getIsActive, true)
                    .count();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("group_id", groupDef.getGroupId());
            m.put("group_name", groupDef.getGroupName());
            m.put("description", groupDef.getDescription());
            m.put("min_trust_level", groupDef.getMinTrustLevel());
            m.put("max_members", groupDef.getMaxMembers());
            m.put("current_members", memberCount);
            m.put("user_trust_level", utg.getTrustLevel());
            m.put("created_at", groupDef.getCreatedAt() != null ? groupDef.getCreatedAt().toString() : null);
            m.put("joined_at", utg.getJoinedAt() != null ? utg.getJoinedAt().toString() : null);
            defs.add(m);
        }
        return Map.of("get_trust_group_defs", defs);
    }

    @Override
    public Map<String, Object> getTrustActivityDefs(UserSessionRequest req) {
        requireStrictSession(req);
        List<Map<String, Object>> defs = trustActivityDefService.lambdaQuery()
                .eq(TrustActivityDef::getIsActive, true)
                .list()
                .stream()
                .map(a -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("activity_id", a.getActivityId());
                    m.put("activity_name", a.getActivityName());
                    m.put("description", a.getDescription());
                    m.put("activity_type", a.getActivityType());
                    m.put("required_level", a.getRequiredLevel());
                    m.put("reward_points", a.getRewardPoints());
                    return m;
                })
                .toList();
        return Map.of("get_trust_activity_defs", defs);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createInvite(CreateInviteRequest req) {
        User user = requireStrictSession(req);
        if (StrUtil.isBlank(req.getInviteNickname())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required field: invite_nickname", "MISSING_NICKNAME");
        }
        if (Long.valueOf(1L).equals(user.getIsBanned())) {
            long now = System.currentTimeMillis() / 1000L;
            long end = user.getBanEndTime() != null ? user.getBanEndTime() : 0L;
            if (end == 0L || now < end) {
                throw new ApiException(HttpStatus.FORBIDDEN, "User account is banned", "USER_BANNED");
            }
        }

        String tokenId = IdUtil.randomUUID();
        String formattedCode = generateFormattedInviteCode();
        long now = System.currentTimeMillis() / 1000L;

        Invite invite = new Invite();
        invite.setInviterUserId(user.getId());
        invite.setTokenId(tokenId);
        invite.setFormattedCode(formattedCode);
        invite.setNickname(StrUtil.subPre(req.getInviteNickname(), 100));
        invite.setCreated(now);
        invite.setUpdatedAt(LocalDateTime.now());
        inviteService.save(invite);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "ok");
        body.put("token_id", tokenId);
        body.put("formatted_code", formattedCode);
        body.put("invite_nickname", invite.getNickname());
        body.put("created", now);
        return body;
    }

    @Override
    public Map<String, Object> verifyInviteCode(VerifyInviteCodeRequest req) {
        User user = requireStrictSession(req);
        if (StrUtil.isBlank(req.getCode())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("error", "Missing required fields", "result", "error"));
        }
        String code = req.getCode().trim().toUpperCase(Locale.ROOT);
        if (!INVITE_CODE_PATTERN.matcher(code).matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("error", "Invalid invite code format", "result", "error"));
        }

        Invite inv = inviteService.lambdaQuery().eq(Invite::getFormattedCode, code).one();
        if (inv == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, Map.of("error", "Invite code not found", "result", "error"));
        }
        if (user.getId().equals(inv.getInviterUserId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("error", "You cannot use your own invite code", "result", "error"));
        }

        Map<String, Object> inviteInfo = new LinkedHashMap<>();
        inviteInfo.put("inviter_user_id", inv.getInviterUserId());
        inviteInfo.put("formatted_code", inv.getFormattedCode());
        inviteInfo.put("nickname", inv.getNickname());
        inviteInfo.put("created_at", inv.getCreated());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "ok");
        body.put("type", "i");
        body.put("code", inv.getTokenId());
        body.put("invite_info", inviteInfo);
        return body;
    }

    @Override
    public Map<String, Object> checkInvite(InviteTokenRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())
                || StrUtil.isBlank(req.getTokenId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of(
                    "error", "Missing required fields",
                    "invite_result", "error",
                    "invite_exists", false
            ));
        }
        Invite inv = inviteService.lambdaQuery().eq(Invite::getTokenId, req.getTokenId()).one();
        if (inv == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, Map.of(
                    "error", "Invite token not found",
                    "invite_result", "error",
                    "invite_exists", false
            ));
        }

        long now = System.currentTimeMillis() / 1000L;
        long created = inv.getCreated() != null ? inv.getCreated() : now;
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("inviter_user_id", inv.getInviterUserId());
        details.put("formatted_code", inv.getFormattedCode());
        details.put("nickname", inv.getNickname());
        details.put("created_at", created);
        details.put("is_available", true);
        details.put("invite_age_seconds", Math.max(0L, now - created));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("invite_token_id", inv.getTokenId());
        body.put("invite_exists", true);
        body.put("invite_result", "ok");
        body.put("invite_details", details);
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> acceptInvite(InviteTokenRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())
                || StrUtil.isBlank(req.getTokenId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of(
                    "error", "Missing required fields",
                    "invite_result", "error"
            ));
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, Map.of(
                    "error", "Invalid user session",
                    "invite_result", "error"
            ));
        }

        Invite inv = inviteService.lambdaQuery().eq(Invite::getTokenId, req.getTokenId()).one();
        if (inv == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, Map.of(
                    "error", "Invite token not found",
                    "invite_result", "error"
            ));
        }
        if (StrUtil.isNotBlank(inv.getFriendId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of(
                    "error", "Invite has already been used",
                    "invite_result", "error"
            ));
        }
        if (user.getId().equals(inv.getInviterUserId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of(
                    "error", "You cannot accept your own invite",
                    "invite_result", "error"
            ));
        }
        long now = System.currentTimeMillis() / 1000L;
        if (inv.getCreated() != null && (now - inv.getCreated()) > INVITE_EXPIRY_SECONDS) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of(
                    "error", "Invite has expired",
                    "invite_result", "error"
            ));
        }

        User inviter = userService.getById(inv.getInviterUserId());
        if (inviter == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, Map.of(
                    "error", "Inviter user not found",
                    "invite_result", "error"
            ));
        }

        inv.setFriendId(user.getId());
        inv.setUpdatedAt(LocalDateTime.now());
        inviteService.updateById(inv);

        friendEntryHelper.ensureRelationship(inviter.getId(), user.getId(), false);
        FriendStatus inviterStatus = friendStatusService.lambdaQuery()
                .eq(FriendStatus::getUserId, inviter.getId())
                .eq(FriendStatus::getFriendId, user.getId())
                .one();
        if (inviterStatus != null && StrUtil.isNotBlank(req.getInviteNickname())) {
            inviterStatus.setNickname(StrUtil.subPre(req.getInviteNickname(), 100));
            friendStatusService.updateById(inviterStatus);
        }
        FriendStatus myStatus = friendStatusService.lambdaQuery()
                .eq(FriendStatus::getUserId, user.getId())
                .eq(FriendStatus::getFriendId, inviter.getId())
                .one();
        if (myStatus != null && StrUtil.isNotBlank(inv.getNickname())) {
            myStatus.setNickname(StrUtil.subPre(inv.getNickname(), 100));
            friendStatusService.updateById(myStatus);
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("invite_result", "ok");
        body.put("result", "ok");
        body.put("token_id", inv.getTokenId());
        body.put("inviter_user_id", inviter.getId());
        body.put("friend_id", user.getId());
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> deleteInvite(InviteTokenRequest req) {
        User user = requireStrictSession(req);
        if (StrUtil.isBlank(req.getTokenId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required field: token_id");
        }
        Invite inv = inviteService.lambdaQuery().eq(Invite::getTokenId, req.getTokenId()).one();
        if (inv == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Invite record not found");
        }
        if (!user.getId().equals(inv.getInviterUserId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Unauthorized to delete this invite");
        }
        Map<String, Object> deleted = new LinkedHashMap<>();
        deleted.put("inviter_user_id", inv.getInviterUserId());
        deleted.put("token_id", inv.getTokenId());
        deleted.put("nickname", inv.getNickname());
        deleted.put("friend_id", inv.getFriendId());
        deleted.put("created", inv.getCreated());
        inviteService.removeById(inv.getId());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "ok");
        body.put("deleted_invite", deleted);
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> removeRelationshipHint(RemoveRelationshipHintRequest req) {
        if (req == null || StrUtil.isBlank(req.getUser()) || StrUtil.isBlank(req.getSession())
                || StrUtil.isBlank(req.getFriend())) {
            return Map.of("result", false, "update_friends", List.of());
        }
        User user = userService.findByIdAndSession(req.getUser(), req.getSession());
        if (user == null) {
            return Map.of("result", false, "update_friends", List.of());
        }
        FriendStatus fs = friendStatusService.lambdaQuery()
                .eq(FriendStatus::getUserId, user.getId())
                .eq(FriendStatus::getFriendId, req.getFriend())
                .one();
        if (fs == null) {
            return Map.of("result", false, "update_friends", List.of());
        }

        if (req.getHint() != null) {
            try {
                int hintId = Integer.parseInt(String.valueOf(req.getHint()));
                friendEntryHelper.clearHint(fs, hintId);
                fs.setUpdatedAt(LocalDateTime.now());
                friendStatusService.updateById(fs);
            } catch (NumberFormatException ignored) {
                // ignore malformed hint id
            }
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", true);
        body.put("update_friends", List.of(friendEntryHelper.compactFriendEntry(fs, true)));
        return body;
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

    private String generateFormattedInviteCode() {
        StringBuilder sb = new StringBuilder(14);
        for (int i = 0; i < 12; i++) {
            if (i > 0 && i % 4 == 0) {
                sb.append('-');
            }
            sb.append(CROCKFORD_ALPHABET.charAt(SECURE_RANDOM.nextInt(CROCKFORD_ALPHABET.length())));
        }
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> loadRelationshipDefs() {
        JSONObject obj = configFileReader.readJsonObject("relationship_abilities.json");
        if (obj == null) {
            return List.of();
        }
        JSONArray arr = obj.getJSONArray("relationship_defs");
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

    private List<Map<String, Object>> filterRelationshipDefsForVersion(List<Map<String, Object>> defs, int[] ver) {
        List<Map<String, Object>> kept = new ArrayList<>();
        for (Map<String, Object> d : defs) {
            String ev = StrUtil.toStringOrNull(d.get("event"));
            if ("SocialIAP".equals(ev)) {
                continue;
            }
            if (!isEventSupported(ev, ver)) {
                continue;
            }
            kept.add(d);
        }
        return kept;
    }

    private boolean isEventSupported(String ev, int[] ver) {
        if (ev == null) {
            return true;
        }
        if ("SocialWarpBlock".equals(ev)) {
            return ver != null && (ver[0] > 0 || ver[1] >= 11);
        }
        if ("SocialLink".equals(ev) || "SocialUnlink".equals(ev)) {
            return ver != null && (ver[0] > 0 || ver[1] >= 12);
        }
        return true;
    }

    private Map<String, Object> buildFallbackHugDef() {
        Map<String, Object> def = new LinkedHashMap<>();
        def.put("id", 26);
        def.put("ability", "hug");
        def.put("pre_reqs", List.of());
        def.put("tier", 0);
        def.put("cost", 0);
        def.put("event", "SocialOffer");
        def.put("icon", "UiSocialHug");
        def.put("unwrap_hint", "accept_hug");
        def.put("gifting_hint", "relationship_hug");
        def.put("anim", "OfferHug");
        def.put("permanent", true);
        def.put("give_also", List.of());
        def.put("icon_locked", "UiSocialHug");
        def.put("listed", true);
        def.put("icon_hint", "UiSocialHug");
        def.put("enabled", true);
        def.put("currency_type", "candles");
        def.put("controller", "king");
        def.put("x", 0);
        def.put("y", 0);
        def.put("reward_type", "heart");
        def.put("reward_amount", 0);
        def.put("anims", List.of(
                "whiteEmbraceHold", "avatarEmbraceHold", "hugTakeF", "hugGiveF",
                "charTwoHugHold", "hugTakeF2", "hugGiveF2"
        ));
        return def;
    }
}
