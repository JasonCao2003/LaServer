package com.laserver.api.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.laserver.api.dto.admin.AdminFriendClearRequest;
import com.laserver.api.dto.admin.AdminFriendListRequest;
import com.laserver.api.dto.admin.AdminFriendSetRequest;
import com.laserver.api.pojo.FriendStatus;
import com.laserver.api.pojo.Friendship;
import com.laserver.api.pojo.User;
import com.laserver.api.service.AdminFriendService;
import com.laserver.api.service.FriendStatusService;
import com.laserver.api.service.FriendshipService;
import com.laserver.api.service.UserService;
import com.laserver.api.util.FriendEntryHelper;
import com.laserver.api.util.PendingMessageBroker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 后台好友控制服务实现（对应 LaServer_PY admin/__init__.py）。
 */
@Service
@RequiredArgsConstructor
public class AdminFriendServiceImpl implements AdminFriendService {

    private final UserService userService;
    private final FriendshipService friendshipService;
    private final FriendStatusService friendStatusService;
    private final FriendEntryHelper friendEntryHelper;
    private final PendingMessageBroker pendingMessageBroker;

    @Override
    public Map<String, Object> listFriends(AdminFriendListRequest req) {
        String userId = req != null ? StrUtil.trim(req.getUser()) : "";
        if (StrUtil.isBlank(userId)) {
            return Map.of("ok", false, "error", "缺少 user");
        }
        String keyword = req.getKeyword() != null ? req.getKeyword().trim().toLowerCase(Locale.ROOT) : "";

        Set<String> otherIds = new LinkedHashSet<>();
        for (Friendship row : friendshipService.lambdaQuery().eq(Friendship::getUserId, userId).list()) {
            if (StrUtil.isNotBlank(row.getFriendId())) {
                otherIds.add(row.getFriendId());
            }
        }
        for (Friendship row : friendshipService.lambdaQuery().eq(Friendship::getFriendId, userId).list()) {
            if (StrUtil.isNotBlank(row.getUserId())) {
                otherIds.add(row.getUserId());
            }
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (String otherId : otherIds) {
            Friendship forward = findFriendship(userId, otherId);
            Friendship reverse = findFriendship(otherId, userId);
            FriendStatus status = friendStatusService.lambdaQuery()
                    .eq(FriendStatus::getUserId, userId)
                    .eq(FriendStatus::getFriendId, otherId)
                    .one();
            User otherUser = userService.getById(otherId);

            String fwdStatus = forward != null ? StrUtil.nullToEmpty(forward.getStatus()) : "";
            String revStatus = reverse != null ? StrUtil.nullToEmpty(reverse.getStatus()) : "";
            String nickname = status != null ? StrUtil.nullToEmpty(status.getNickname()) : "";
            String remark = otherUser != null ? StrUtil.nullToEmpty(otherUser.getRemark()) : "";
            String deviceName = otherUser != null ? StrUtil.nullToEmpty(otherUser.getDeviceName()) : "";

            if (StrUtil.isNotBlank(keyword)) {
                boolean matched = otherId.toLowerCase(Locale.ROOT).contains(keyword)
                        || nickname.toLowerCase(Locale.ROOT).contains(keyword)
                        || remark.toLowerCase(Locale.ROOT).contains(keyword)
                        || deviceName.toLowerCase(Locale.ROOT).contains(keyword);
                if (!matched) {
                    continue;
                }
            }

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("friend_id", otherId);
            item.put("status", fwdStatus);
            item.put("reverse_status", revStatus);
            item.put("two_way", forward != null && reverse != null);
            item.put("nickname", nickname);
            item.put("given", status != null && status.getGiven() != null ? status.getGiven() : 0L);
            item.put("recvd", status != null && status.getRecvd() != null ? status.getRecvd() : 0L);
            item.put("remark", remark);
            item.put("device_name", deviceName);
            rows.add(item);
        }

        rows.sort(Comparator
                .comparing((Map<String, Object> r) -> !"active".equals(r.get("status")))
                .thenComparing(r -> StrUtil.blankToDefault((String) r.get("nickname"), (String) r.get("friend_id"))));

        return Map.of("ok", true, "user", userId, "count", rows.size(), "friends", rows);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> setFriends(AdminFriendSetRequest req) {
        String userId = req != null ? StrUtil.trim(req.getUser()) : "";
        String friendId = req != null ? req.resolveFriendId() : "";
        String action = req != null ? req.resolveAction() : "add";

        if (StrUtil.isBlank(userId) || StrUtil.isBlank(friendId) || userId.equals(friendId)) {
            return Map.of("ok", false, "detail", "参数无效", "action", action, "user", userId, "friend", friendId, "pushed", false);
        }

        String detail;
        boolean ok = true;
        if ("remove".equals(action)) {
            setRemovedDirection(userId, friendId);
            setRemovedDirection(friendId, userId);
            detail = "removed";
        } else if ("add".equals(action) || "restore".equals(action)) {
            friendEntryHelper.ensureRelationship(userId, friendId, true);
            setActiveDirection(userId, friendId);
            setActiveDirection(friendId, userId);
            detail = action;
        } else {
            ok = false;
            detail = "unsupported action: " + action;
        }

        boolean pushed = false;
        if (ok) {
            pushFriendsUpdated(userId, friendId);
            pushed = true;
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("ok", ok);
        resp.put("detail", detail);
        resp.put("action", action);
        resp.put("user", userId);
        resp.put("friend", friendId);
        resp.put("pushed", pushed);
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> clearFriends(AdminFriendClearRequest req) {
        String userId = req != null ? StrUtil.trim(req.getUser()) : "";
        if (StrUtil.isBlank(userId)) {
            return Map.of("ok", false, "error", "缺少 user");
        }

        Set<String> ids = new LinkedHashSet<>();
        for (Friendship row : friendshipService.lambdaQuery().eq(Friendship::getUserId, userId).list()) {
            if (StrUtil.isNotBlank(row.getFriendId()) && !userId.equals(row.getFriendId())) {
                ids.add(row.getFriendId());
            }
        }
        for (Friendship row : friendshipService.lambdaQuery().eq(Friendship::getFriendId, userId).list()) {
            if (StrUtil.isNotBlank(row.getUserId()) && !userId.equals(row.getUserId())) {
                ids.add(row.getUserId());
            }
        }

        List<String> sortedIds = ids.stream().sorted().toList();
        List<String> removed = new ArrayList<>(sortedIds.size());
        for (String fid : sortedIds) {
            setRemovedDirection(userId, fid);
            setRemovedDirection(fid, userId);
            removed.add(fid);
        }

        if (!removed.isEmpty()) {
            List<String> notifyTargets = new ArrayList<>(removed.size() + 1);
            notifyTargets.add(userId);
            notifyTargets.addAll(removed);
            pushFriendsUpdated(notifyTargets.toArray(new String[0]));
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("ok", true);
        resp.put("user", userId);
        resp.put("removed", removed);
        resp.put("removed_count", removed.size());
        resp.put("failed", List.of());
        return resp;
    }

    private Friendship findFriendship(String userId, String friendId) {
        return friendshipService.lambdaQuery()
                .eq(Friendship::getUserId, userId)
                .eq(Friendship::getFriendId, friendId)
                .one();
    }

    private void setActiveDirection(String uid, String fid) {
        Friendship f = findFriendship(uid, fid);
        if (f != null && !"active".equals(f.getStatus())) {
            f.setStatus("active");
            f.setUpdatedAt(LocalDateTime.now());
            friendshipService.updateById(f);
        }
        FriendStatus fs = friendStatusService.lambdaQuery()
                .eq(FriendStatus::getUserId, uid)
                .eq(FriendStatus::getFriendId, fid)
                .one();
        if (fs != null && Boolean.TRUE.equals(fs.getLocalSoftDeleted())) {
            fs.setLocalSoftDeleted(false);
            fs.setUpdatedAt(LocalDateTime.now());
            friendStatusService.updateById(fs);
        }
    }

    private void setRemovedDirection(String uid, String fid) {
        Friendship f = findFriendship(uid, fid);
        if (f != null) {
            f.setStatus("removed");
            f.setUpdatedAt(LocalDateTime.now());
            friendshipService.updateById(f);
        }
        FriendStatus fs = friendStatusService.lambdaQuery()
                .eq(FriendStatus::getUserId, uid)
                .eq(FriendStatus::getFriendId, fid)
                .one();
        if (fs != null) {
            fs.setLocalSoftDeleted(true);
            fs.setUpdatedAt(LocalDateTime.now());
            friendStatusService.updateById(fs);
        }
    }

    private void pushFriendsUpdated(String... userIds) {
        long nowMs = System.currentTimeMillis();
        for (String uid : userIds) {
            if (StrUtil.isBlank(uid)) {
                continue;
            }
            Map<String, Object> msg = new LinkedHashMap<>();
            msg.put("type", "friends_updated");
            msg.put("sender_id", "system");
            msg.put("msg_id", IdUtil.fastUUID());
            msg.put("msg", "");
            msg.put("ch", "system");
            msg.put("timestamp", nowMs);
            pendingMessageBroker.enqueue(uid, msg);
        }
    }
}
