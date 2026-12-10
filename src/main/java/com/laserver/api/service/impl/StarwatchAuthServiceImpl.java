package com.laserver.api.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.json.JSONUtil;
import com.laserver.api.dto.starwatch.StarwatchAuthRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.pojo.User;
import com.laserver.api.service.StarwatchAuthService;
import com.laserver.api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Starwatch MQTT 遥测认证服务实现（对应 LaServer_PY starwatch/auth/auth.py）。
 */
@Service
@RequiredArgsConstructor
public class StarwatchAuthServiceImpl implements StarwatchAuthService {

    private static final String JWT_SECRET = "SkyTidePrivateServer";
    private static final String BROKER_URL = "stream.starwatch.ai";
    private static final List<String> BLOCKED_EVENTS = List.of(
            "account_resource_waiting",
            "candle_accepted_cost",
            "checkpoint",
            "dayhm_manta_count_03",
            "debug_trace",
            "find_prev_game_request",
            "match_joined",
            "net_game_connect_attempt",
            "net_game_move_timeout",
            "sync_user_data",
            "*_loaded",
            "loaded_*",
            "player_nearby",
            "player_nearby_left"
    );

    private final UserService userService;

    @Override
    public Map<String, Object> authenticate(StarwatchAuthRequest req) {
        String sessionToken = req != null ? StrUtil.nullToEmpty(req.getSessionToken()) : "";
        User user = StrUtil.isNotBlank(sessionToken)
                ? userService.lambdaQuery().eq(User::getSession, sessionToken).one()
                : null;
        if (user == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "not_found");
        }

        String userId = user.getId();
        String deviceId = req != null ? StrUtil.nullToEmpty(req.getDeviceId()) : "";
        String starwatchSessionId = IdUtil.fastUUID();
        String suffix = IdUtil.fastSimpleUUID().substring(0, 22);
        String clientId = "sky-beta-game-" + suffix;
        String username = "user::" + suffix;
        String jwtToken = createJwtToken(clientId, userId, username, deviceId);

        Map<String, Object> mqtt = new LinkedHashMap<>();
        mqtt.put("clientId", clientId);
        mqtt.put("username", username);
        mqtt.put("password", jwtToken);
        mqtt.put("brokerUrl", BROKER_URL);

        Map<String, Object> settings = new LinkedHashMap<>();
        settings.put("enableEventPublishing", true);
        settings.put("blockedEvents", BLOCKED_EVENTS);

        Map<String, Object> acls = new LinkedHashMap<>();
        acls.put("publish", List.of(
                "sky/beta/device/" + deviceId + "/user/" + userId + "/event/+",
                "sky/beta/device/" + deviceId + "/user/" + userId + "/remote/prompt",
                "sky/beta/device/" + deviceId + "/user/" + userId + "/challenge/response"
        ));
        acls.put("subscribe", List.of(
                "sky/beta/device/" + deviceId + "/user/" + userId + "/remote/submit",
                "sky/beta/device/" + deviceId + "/user/" + userId + "/challenge/submit"
        ));

        long nowMs = System.currentTimeMillis();
        Map<String, Object> serverTime = new LinkedHashMap<>();
        serverTime.put("requestStartMillis", nowMs);
        serverTime.put("requestEndMillis", nowMs + 15L);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("mqtt", mqtt);
        resp.put("settings", settings);
        resp.put("acls", acls);
        resp.put("ownerId", "sky::beta::game::" + suffix);
        resp.put("isJwt", true);
        resp.put("expiresSeconds", 86400);
        resp.put("starwatchSessionId", starwatchSessionId);
        resp.put("serverTime", serverTime);
        return resp;
    }

    private String createJwtToken(String clientId, String userId, String username, String deviceId) {
        long nowSec = System.currentTimeMillis() / 1000L;
        Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");

        Map<String, Object> acl = new LinkedHashMap<>();
        acl.put("pub", List.of(
                "sky/beta/device/" + deviceId + "/user/" + userId + "/event/+",
                "sky/live/device/" + deviceId + "/user/" + userId + "/remote/prompt"
        ));
        acl.put("sub", List.of(
                "sky/live/device/" + deviceId + "/user/" + userId + "/remote/submit"
        ));

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("client_id", clientId);
        payload.put("username", username);
        payload.put("acl", acl);
        payload.put("iat", nowSec);
        payload.put("iss", "sw-auth");
        payload.put("aud", "sw-broker");
        payload.put("exp", nowSec + 86400L);
        payload.put("jit", IdUtil.fastSimpleUUID().substring(0, 22));

        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        String headerB64 = encoder.encodeToString(JSONUtil.toJsonStr(header).getBytes(StandardCharsets.UTF_8));
        String payloadB64 = encoder.encodeToString(JSONUtil.toJsonStr(payload).getBytes(StandardCharsets.UTF_8));
        String signingInput = headerB64 + "." + payloadB64;
        byte[] sigBytes = SecureUtil.hmacSha256(JWT_SECRET.getBytes(StandardCharsets.UTF_8)).digest(signingInput);
        return signingInput + "." + encoder.encodeToString(sigBytes);
    }
}
