package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.json.JSONObject;
import com.laserver.api.dto.room.FindPreviousOrEmptyRequest;
import com.laserver.api.dto.room.JoinFriendGameRequest;
import com.laserver.api.dto.room.SetJoinableRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.pojo.GameServer;
import com.laserver.api.pojo.ServerAssignment;
import com.laserver.api.pojo.User;
import com.laserver.api.pojo.UserOnlineStatus;
import com.laserver.api.service.AccountRoomService;
import com.laserver.api.service.GameServerService;
import com.laserver.api.service.ServerAssignmentService;
import com.laserver.api.service.UserOnlineStatusService;
import com.laserver.api.service.UserService;
import com.laserver.api.util.ConfigFileReader;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 账号房间与联机分配服务实现（对应 LaServer_PY account/join_friend_game, find_previous_or_empty, set_joinable）。
 */
@Service
@RequiredArgsConstructor
public class AccountRoomServiceImpl implements AccountRoomService {

    private final UserService userService;
    private final GameServerService gameServerService;
    private final ServerAssignmentService serverAssignmentService;
    private final UserOnlineStatusService userOnlineStatusService;
    private final ConfigFileReader configFileReader;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> joinFriendGame(JoinFriendGameRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())
                || StrUtil.isBlank(req.getFriendId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required parameters");
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session or user not found");
        }
        String friendId = req.getFriendId();
        if (userService.getById(friendId) == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "FRIEND_NOT_FOUND");
        }

        ServerAssignment friendAssign = serverAssignmentService.lambdaQuery()
                .eq(ServerAssignment::getUserId, friendId)
                .orderByDesc(ServerAssignment::getMoveTs)
                .last("LIMIT 1")
                .one();
        if (friendAssign == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "FRIEND_NOT_IN_GAME");
        }

        long nowMs = System.currentTimeMillis();
        ServerAssignment newAssign = new ServerAssignment();
        newAssign.setUserId(user.getId());
        newAssign.setServerUri(friendAssign.getServerUri());
        newAssign.setMoveTs(nowMs);
        newAssign.setSignature(friendAssign.getSignature());
        newAssign.setSig(friendAssign.getSig());
        newAssign.setPsOnly(friendAssign.getPsOnly());
        newAssign.setPlatformFilter(friendAssign.getPlatformFilter());
        newAssign.setCreatedAt(LocalDateTime.now());
        newAssign.setUpdatedAt(LocalDateTime.now());
        serverAssignmentService.save(newAssign);

        UserOnlineStatus onlineStatus = userOnlineStatusService.lambdaQuery()
                .eq(UserOnlineStatus::getUserId, user.getId())
                .eq(UserOnlineStatus::getFriendId, friendId)
                .one();
        if (onlineStatus != null) {
            onlineStatus.setIsOnline(true);
            onlineStatus.setLastSeen(LocalDateTime.now());
            userOnlineStatusService.updateById(onlineStatus);
        } else {
            UserOnlineStatus status = new UserOnlineStatus();
            status.setUserId(user.getId());
            status.setFriendId(friendId);
            status.setIsOnline(true);
            status.setLastSeen(LocalDateTime.now());
            status.setCreatedAt(LocalDateTime.now());
            userOnlineStatusService.save(status);
        }

        Map<String, Object> moveToGame = new LinkedHashMap<>();
        moveToGame.put("signature", friendAssign.getSignature());
        moveToGame.put("sig", friendAssign.getSig());
        moveToGame.put("target_id", friendId);
        moveToGame.put("client_changelist", StrUtil.blankToDefault(req.getClientChangelist(), "282913"));
        moveToGame.put("ps_only", Boolean.TRUE.equals(friendAssign.getPsOnly()));
        moveToGame.put("platform_filter", friendAssign.getPlatformFilter() != null ? friendAssign.getPlatformFilter() : 0L);
        moveToGame.put("public_ip", StrUtil.blankToDefault(req.getPublicIp(), "0.0.0.0"));
        moveToGame.put("private_ip", StrUtil.blankToDefault(req.getPrivateIp(), "127.0.0.1"));
        moveToGame.put("port", req.getPort() != null ? req.getPort() : 42336);
        moveToGame.put("level", req.getLevel() != null ? req.getLevel() : 3526133726L);
        moveToGame.put("level_hash", req.getLevelHash() != null ? req.getLevelHash() : 30890L);
        moveToGame.put("client_version", req.getClientVersion() != null ? req.getClientVersion() : 5023);
        moveToGame.put("players", List.of(friendId));
        moveToGame.put("move_ts", nowMs);
        moveToGame.put("event_id", req.getEventId() != null ? req.getEventId() : 0L);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("move_to_game", moveToGame);
        resp.put("is_joinable", true);
        resp.put("is_dnd", false);
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> findPreviousOrEmpty(FindPreviousOrEmptyRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session or user not found");
        }

        if (user.getIsBanned() != null && user.getIsBanned() == 1L) {
            long now = System.currentTimeMillis() / 1000L;
            long banEnd = user.getBanEndTime() != null ? user.getBanEndTime() : 0L;
            if (banEnd == 0L || now < banEnd) {
                throw new ApiException(HttpStatus.NOT_ACCEPTABLE, "账号已被封禁");
            }
            user.setIsBanned(0L);
            user.setBanDuration(0L);
            user.setBanStartTime(0L);
            user.setBanEndTime(0L);
            userService.updateById(user);
        }

        JSONObject roomCfg = configFileReader.readJsonObject("room_config.json");
        boolean singleShared = roomCfg == null || roomCfg.getBool("single_shared_room", true);
        if (singleShared) {
            String cfgHost = roomCfg != null ? roomCfg.getStr("ip_host") : null;
            String host = StrUtil.isNotBlank(cfgHost) ? cfgHost.trim() : detectLanIp();
            int port = roomCfg != null ? roomCfg.getInt("realtime_port", 25565) : 25565;
            String uri = host + ":" + port;
            return roomResponse(uri, System.currentTimeMillis() / 1000L, genSig(uri, "signature"), genSig(uri, "sig"), false, 0L);
        }

        boolean forceEmpty = Boolean.TRUE.equals(req.getForceEmpty());
        if (!forceEmpty) {
            ServerAssignment prev = serverAssignmentService.lambdaQuery()
                    .eq(ServerAssignment::getUserId, user.getId())
                    .orderByDesc(ServerAssignment::getUpdatedAt)
                    .last("LIMIT 1")
                    .one();
            if (prev != null && StrUtil.isNotBlank(prev.getServerUri())) {
                GameServer activeRoom = gameServerService.lambdaQuery()
                        .eq(GameServer::getServerUri, prev.getServerUri())
                        .eq(GameServer::getIsActive, true)
                        .one();
                if (activeRoom != null) {
                    return roomResponse(
                            prev.getServerUri(),
                            prev.getMoveTs() != null ? prev.getMoveTs() : System.currentTimeMillis() / 1000L,
                            prev.getSignature(),
                            prev.getSig(),
                            Boolean.TRUE.equals(prev.getPsOnly()),
                            prev.getPlatformFilter() != null ? prev.getPlatformFilter() : 0L
                    );
                }
            }
        }

        GameServer room = gameServerService.lambdaQuery()
                .eq(GameServer::getIsActive, true)
                .orderByAsc(GameServer::getCurrentPlayers)
                .orderByAsc(GameServer::getId)
                .last("LIMIT 1")
                .one();
        if (room == null || StrUtil.isBlank(room.getServerUri())) {
            String fallbackUri = detectLanIp() + ":25565";
            return roomResponse(fallbackUri, System.currentTimeMillis() / 1000L,
                    genSig(fallbackUri, "signature"), genSig(fallbackUri, "sig"), false, 0L);
        }

        room.setCurrentPlayers((room.getCurrentPlayers() != null ? room.getCurrentPlayers() : 0L) + 1L);
        gameServerService.updateById(room);

        long now = System.currentTimeMillis() / 1000L;
        String uri = room.getServerUri();
        String signature = genSig(uri, "signature");
        String sig = genSig(uri, "sig");

        ServerAssignment existing = serverAssignmentService.lambdaQuery()
                .eq(ServerAssignment::getUserId, user.getId())
                .orderByDesc(ServerAssignment::getUpdatedAt)
                .last("LIMIT 1")
                .one();
        if (existing != null) {
            existing.setServerUri(uri);
            existing.setMoveTs(now);
            existing.setSignature(signature);
            existing.setSig(sig);
            existing.setPsOnly(false);
            existing.setPlatformFilter(0L);
            existing.setUpdatedAt(LocalDateTime.now());
            serverAssignmentService.updateById(existing);
        } else {
            ServerAssignment assign = new ServerAssignment();
            assign.setUserId(user.getId());
            assign.setServerUri(uri);
            assign.setMoveTs(now);
            assign.setSignature(signature);
            assign.setSig(sig);
            assign.setPsOnly(false);
            assign.setPlatformFilter(0L);
            assign.setCreatedAt(LocalDateTime.now());
            assign.setUpdatedAt(LocalDateTime.now());
            serverAssignmentService.save(assign);
        }

        return roomResponse(uri, now, signature, sig, false, 0L);
    }

    @Override
    public Map<String, Object> setJoinable(SetJoinableRequest req) {
        if (req == null || req.getJoinable() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required parameter: joinable");
        }
        return Map.of("joinable", req.getJoinable());
    }

    private Map<String, Object> roomResponse(String uri, long moveTs, String signature, String sig,
                                             boolean psOnly, long platformFilter) {
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("uri", uri);
        resp.put("move_ts", moveTs);
        resp.put("signature", signature);
        resp.put("sig", sig);
        resp.put("ps_only", psOnly);
        resp.put("platform_filter", platformFilter);
        return resp;
    }

    private String genSig(String uri, String salt) {
        return SecureUtil.sha256(uri + ":" + salt).substring(0, 32);
    }

    private String detectLanIp() {
        try (java.net.DatagramSocket socket = new java.net.DatagramSocket()) {
            socket.connect(java.net.InetAddress.getByName("8.8.8.8"), 80);
            String ip = socket.getLocalAddress().getHostAddress();
            if (StrUtil.isNotBlank(ip) && !"0.0.0.0".equals(ip)) {
                return ip;
            }
        } catch (Exception ignored) {
            // fallback to localhost
        }
        return "127.0.0.1";
    }
}
