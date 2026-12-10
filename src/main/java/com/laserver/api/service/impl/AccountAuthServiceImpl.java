package com.laserver.api.service.impl;

import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.laserver.api.config.LaServerProperties;
import com.laserver.api.dto.auth.AccountCreateRequest;
import com.laserver.api.dto.auth.AccountLoginRequest;
import com.laserver.api.dto.auth.AuthCreateRequest;
import com.laserver.api.dto.auth.AuthInfoVo;
import com.laserver.api.exception.ApiException;
import com.laserver.api.converter.AccountAuthMapper;
import com.laserver.api.pojo.User;
import com.laserver.api.service.AccountAuthService;
import com.laserver.api.service.UserCurrencyService;
import com.laserver.api.service.UserService;
import com.laserver.api.util.LegacyClientCompat;
import com.laserver.api.util.UserAgentParser;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 账号创建与登录认证业务实现（迁移自 LaServer_PY auth_create/create/auth_login/login）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountAuthServiceImpl implements AccountAuthService {

    private static final String AUTO_AUTH_MARK = "AUTO_AUTH";
    private static final String ZERO_KEY_64 = "0".repeat(64);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final List<String> AUTH_CREATE_RESOURCES = List.of(
            "device_capabilities", "userdata", "set_friends", "set_friend_status", "online_friends",
            "set_random", "currency", "forge_rates", "motd", "outfit_defs", "achievements",
            "achievement_stats", "relationship_defs", "questionnaires", "event_schedule",
            "set_world_quests", "iap_list", "invite_list", "unlocks", "get_shop", "spirit_shops",
            "collectibles", "wing_buffs", "gift_messages", "set_app_badge_number", "get_consumable_defs",
            "get_consumables", "get_buff_defs", "get_buffs", "get_lootboxes", "checkpoints",
            "generic_shop_defs", "external_account_friends", "serendipity_matches", "get_star_tag_defs",
            "status_unlocks", "free_gifts", "get_map_defs", "achievement_defs", "achievement_stats_tracking",
            "event_currency_defs", "infractions", "messages", "external_links"
    );

    private static final List<String> ACCOUNT_CREATE_RESOURCES = List.of(
            "device_capabilities", "userdata", "set_friends", "set_friend_statues", "online_friends",
            "set_rank", "currency", "forge_rates", "motd", "outfit_defs", "achievements",
            "achievement_stats", "relationship_defs", "questionnaires", "event_schedule",
            "set_world_quests", "iap_list", "invite_list", "unlocks", "get_shop", "spirit_shops",
            "collectibles", "wing_buffs", "gift_messages", "set_app_badge_number", "get_consumable_defs",
            "get_consumables", "get_buff_defs", "get_buffs", "get_lootboxes", "checkpoints",
            "generic_shop_defs", "external_account_friends", "serendipity_matches", "get_star_tag_defs",
            "status_unlocks", "free_gifts", "get_map_defs", "achievement_defs", "achievement_stats_tracking",
            "event_currency_defs", "infractions", "messages"
    );

    private static final List<String> AUTH_LOGIN_RESOURCES = List.of(
            "device_capabilities", "userdata", "set_friends", "set_friend_statues",
            "online_friends", "set_rank", "currency", "forge_rates", "motd",
            "outfit_defs", "achievements", "achievement_stats", "relationship_defs",
            "questionnaires", "event_schedule", "set_world_quests", "iap_list",
            "invite_list", "unlocks", "get_shop", "spirit_shops", "collectibles",
            "wing_buffs", "gift_messages", "set_app_badge_number", "get_consumable_defs",
            "get_consumables", "get_buff_defs", "get_buffs", "get_lootboxes",
            "checkpoints", "generic_shop_defs", "external_account_friends",
            "serendipity_matches", "get_star_tag_defs", "status_unlocks", "free_gifts",
            "get_map_defs", "achievement_defs", "achievement_stats_tracking",
            "event_currency_defs", "infractions", "get_user_profile", "emote_sequences",
            "messages"
    );

    private final UserService userService;
    private final UserCurrencyService userCurrencyService;
    private final AccountAuthMapper accountAuthMapper;
    private final LaServerProperties properties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> authCreate(AuthCreateRequest req, HttpServletRequest request) {
        if (req == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Empty request body");
        }
        validateAuthCreateKeys(req);

        long createdAt = System.currentTimeMillis() / 1000L;
        boolean autoAuthorized = shouldAutoAuthorize(createdAt);
        String userId = IdUtil.randomUUID();
        String deviceIdentifier = IdUtil.randomUUID();
        String session = autoAuthorized ? IdUtil.fastSimpleUUID() : "UNAUTH_" + IdUtil.fastSimpleUUID().substring(0, 25);
        String recoveryToken = DigestUtil.sha256Hex(IdUtil.randomUUID());
        String deviceName = StrUtil.blankToDefault(req.getDeviceName(), "Unknown Device");

        User newUser = buildUser(userId, deviceName, deviceIdentifier, session, recoveryToken,
                createdAt, autoAuthorized, request);
        userService.save(newUser);
        initCurrencySafely(userId);

        log.info("新用户注册成功(authCreate), userId={}, autoAuthorized={}", userId, autoAuthorized);

        AuthInfoVo authInfo = accountAuthMapper.toAuthInfoVo(newUser, deviceIdentifier, generateClientKey());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("authinfo", authInfo);
        body.put("session", newUser.getSession());
        body.put("resource_list", AUTH_CREATE_RESOURCES);
        body.put("authorization_required", true);
        body.put("message", "账号已创建，等待管理员授权后才能登录");
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createAccount(AccountCreateRequest req, HttpServletRequest request) {
        if (req == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Empty request body");
        }
        String userAgent = StrUtil.nullToEmpty(request.getHeader("User-Agent"));
        boolean legacy = LegacyClientCompat.isLegacyRequest(userAgent)
                || LegacyClientCompat.looksLikeLegacyCreate(
                        req.getDeviceName(), req.getSig(), req.getDeviceKey(), req.getHashes());
        if (legacy) {
            fillLegacyCreateDefaults(req);
        }
        validateAccountCreateKeys(req);

        UserAgentParser.DeviceInfo deviceInfo = UserAgentParser.parse(userAgent);
        String deviceName = StrUtil.blankToDefault(req.getDeviceName(), "NO_DEVICE_NAME");
        if ("NO_DEVICE_NAME".equals(deviceName)) {
            deviceName = StrUtil.blankToDefault(deviceInfo.deviceType(), "Unknown Device");
        }

        long createdAt = System.currentTimeMillis() / 1000L;
        boolean autoAuthorized = shouldAutoAuthorize(createdAt);
        String userId = IdUtil.randomUUID();
        String deviceIdentifier = IdUtil.fastSimpleUUID();
        String session = IdUtil.fastSimpleUUID();
        String recoveryToken = IdUtil.fastSimpleUUID() + IdUtil.fastSimpleUUID();

        User newUser = buildUser(userId, deviceName, deviceIdentifier, session, recoveryToken,
                createdAt, autoAuthorized, request);
        userService.save(newUser);
        initCurrencySafely(userId);

        log.info("用户 {} 已成功创建(createAccount), autoAuthorized={}", userId, autoAuthorized);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("user", newUser.getId());
        body.put("device", deviceIdentifier);
        body.put("key", ZERO_KEY_64);
        body.put("session", session);
        body.put("resource_list", ACCOUNT_CREATE_RESOURCES);
        if (LegacyClientCompat.isLegacyRequest(userAgent)) {
            LegacyClientCompat.fillLegacyResponseFields(body, deviceIdentifier);
        }
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> authLogin(AccountLoginRequest req, HttpServletRequest request) {
        String userId = extractValidatedUserId(req, true);
        User user = userService.getById(userId);
        if (user == null) {
            user = recreateMissingAccount(userId, req.getDeviceName(), request);
            if (user == null) {
                Map<String, Object> notFound = new LinkedHashMap<>();
                notFound.put("result", "not_found");
                notFound.put("message", "用户不存在");
                notFound.put("user_id", userId);
                return notFound;
            }
        }

        checkBanAndAuthorization(user, false);

        String newSession = IdUtil.fastSimpleUUID();
        user.setSession(newSession);
        user.setRecoveryToken(IdUtil.fastSimpleUUID() + IdUtil.fastSimpleUUID());
        applyLoginRequestMetadata(user, request, true);
        userService.updateById(user);

        String host = StrUtil.blankToDefault(request.getHeader("Host"), request.getServerName());
        String scheme = request.isSecure() ? "wss" : "ws";
        String wsUrl = scheme + "://" + host + "/account/ws";
        String wsAuth = "Basic " + Base64.getEncoder()
                .encodeToString((user.getId() + ":" + user.getSession()).getBytes(StandardCharsets.UTF_8));

        String deviceId = req.getDevice();
        if (StrUtil.isBlank(deviceId) || deviceId.length() < 32) {
            deviceId = IdUtil.randomUUID();
        }

        AuthInfoVo authInfo = accountAuthMapper.toAuthInfoVo(user, deviceId, generateClientKey());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("authinfo", authInfo);
        body.put("session", user.getSession());
        body.put("websocket_url", wsUrl);
        body.put("websocket_auth", wsAuth);
        body.put("resource_list", AUTH_LOGIN_RESOURCES);
        body.put("external_links", StrUtil.isNotBlank(user.getPlatform()) ? List.of(user.getPlatform()) : List.of());
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> login(AccountLoginRequest req, HttpServletRequest request) {
        if (req == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Empty request body");
        }
        String userAgent = StrUtil.nullToEmpty(request.getHeader("User-Agent"));
        if (StrUtil.isBlank(req.getUser())) {
            boolean legacy = LegacyClientCompat.isLegacyRequest(userAgent)
                    || LegacyClientCompat.looksLikeLegacyLogin(req.getUser(), req.getDevice(), req.getType());
            if (legacy && StrUtil.isNotBlank(req.getDevice())) {
                User legacyUser = userService.lambdaQuery()
                        .eq(User::getDeviceIdentifier, req.getDevice().trim())
                        .one();
                if (legacyUser == null) {
                    throw new ApiException(HttpStatus.NOT_FOUND, "User not found");
                }
                req.setUser(legacyUser.getId());
                log.info("老客户端登录: device={} -> user={}", req.getDevice(), legacyUser.getId());
            }
        }

        String userId = extractValidatedUserId(req, false);
        User user = userService.getById(userId);
        if (user == null) {
            user = recreateMissingAccount(userId, req.getDeviceName(), request);
            if (user == null) {
                throw new ApiException(HttpStatus.NOT_FOUND, "User not found");
            }
        }

        checkBanAndAuthorization(user, true);

        String newSession = IdUtil.fastSimpleUUID();
        user.setSession(newSession);
        if (Boolean.TRUE.equals(req.getRequestRecoveryToken())) {
            user.setRecoveryToken(IdUtil.fastSimpleUUID());
        }
        if (StrUtil.isNotBlank(req.getDevice())) {
            user.setDeviceIdentifier(req.getDevice());
        }
        applyLoginRequestMetadata(user, request, false);
        userService.updateById(user);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("user", user.getId());
        body.put("device", null);
        body.put("key", ZERO_KEY_64);
        body.put("session", newSession);
        body.put("resource_list", ACCOUNT_CREATE_RESOURCES);
        if (LegacyClientCompat.isLegacyRequest(userAgent)) {
            String fallbackDevice = StrUtil.blankToDefault(req.getDevice(), user.getDeviceIdentifier());
            LegacyClientCompat.fillLegacyResponseFields(body, fallbackDevice);
        }
        return body;
    }

    private void validateAuthCreateKeys(AuthCreateRequest req) {
        List<String> missing = new ArrayList<>();
        if (req.getType() == null) missing.add("type");
        if (req.getDeviceName() == null) missing.add("device_name");
        if (req.getDeviceToken() == null) missing.add("device_token");
        if (req.getProduction() == null) missing.add("production");
        if (req.getTosVersion() == null) missing.add("tos_version");
        if (req.getDeviceKey() == null) missing.add("device_key");
        if (req.getSigTs() == null) missing.add("sig_ts");
        if (req.getSig() == null) missing.add("sig");
        if (req.getHashes() == null) missing.add("hashes");
        if (!missing.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required keys: " + String.join(", ", missing));
        }
    }

    private void fillLegacyCreateDefaults(AccountCreateRequest req) {
        if (req.getLanguage() == null) req.setLanguage("zh-Hans");
        if (req.getTosVersion() == null) req.setTosVersion("0");
        if (req.getDeviceKey() == null) req.setDeviceKey("");
        if (req.getSigTs() == null) req.setSigTs(0);
        if (req.getSig() == null) req.setSig("");
        if (req.getHashes() == null) req.setHashes(List.of());
        if (req.getLinkExternal() == null) req.setLinkExternal(Map.of());
        if (StrUtil.isBlank(req.getDeviceName())) req.setDeviceName("iOS");
    }

    private void validateAccountCreateKeys(AccountCreateRequest req) {
        List<String> missing = new ArrayList<>();
        if (req.getDeviceName() == null) missing.add("device_name");
        if (req.getLanguage() == null) missing.add("language");
        if (req.getTosVersion() == null) missing.add("tos_version");
        if (req.getLinkExternal() == null) missing.add("link_external");
        if (req.getDeviceKey() == null) missing.add("device_key");
        if (req.getSigTs() == null) missing.add("sig_ts");
        if (req.getSig() == null) missing.add("sig");
        if (req.getHashes() == null) missing.add("hashes");
        if (!missing.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required keys: " + String.join(", ", missing));
        }
    }

    private String extractValidatedUserId(AccountLoginRequest req, boolean withDetailedCode) {
        if (req == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Empty request body", withDetailedCode ? "EMPTY_BODY" : null);
        }
        if (req.getUser() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    withDetailedCode ? "缺少必要字段: user" : "Missing required field: user",
                    withDetailedCode ? "MISSING_FIELD" : null);
        }
        String userId = req.getUser().trim();
        if (userId.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    withDetailedCode ? "无效的用户ID格式" : "Invalid user ID format",
                    withDetailedCode ? "INVALID_USER_ID" : null);
        }
        return userId;
    }

    private User buildUser(String userId, String deviceName, String deviceIdentifier, String session,
                           String recoveryToken, long createdAt, boolean autoAuthorized, HttpServletRequest request) {
        String userAgent = StrUtil.nullToEmpty(request.getHeader("User-Agent"));
        UserAgentParser.DeviceInfo deviceInfo = UserAgentParser.parse(userAgent);

        User user = new User();
        user.setId(userId);
        user.setDevice(StrUtil.subPre(deviceName, 255));
        user.setDeviceIdentifier(deviceIdentifier);
        user.setSession(session);
        user.setRecoveryToken(recoveryToken);
        user.setPlatform("");
        user.setIpAddress(request.getRemoteAddr());
        user.setIsAuthorized(autoAuthorized ? 1L : 0L);
        user.setIsBanned(0L);
        user.setRemark(autoAuthorized ? AUTO_AUTH_MARK : "");
        user.setCreatedAt(createdAt);
        user.setDeviceName(StrUtil.subPre(deviceName, 255));
        user.setDeviceType(deviceInfo.deviceType());
        user.setDeviceModel(deviceInfo.deviceModel());
        user.setDeviceOs(deviceInfo.os());
        user.setUserAgent(StrUtil.subPre(userAgent, 500));
        return user;
    }

    private User recreateMissingAccount(String userId, String reqDeviceName, HttpServletRequest request) {
        if (!properties.isAutoCreateAccount() || StrUtil.isBlank(userId)) {
            return null;
        }
        String userAgent = StrUtil.nullToEmpty(request.getHeader("User-Agent"));
        UserAgentParser.DeviceInfo deviceInfo = UserAgentParser.parse(userAgent);
        String deviceName = StrUtil.isNotBlank(reqDeviceName)
                ? reqDeviceName.trim()
                : StrUtil.blankToDefault(deviceInfo.deviceType(), "Unknown Device");

        long createdAt = System.currentTimeMillis() / 1000L;
        boolean autoAuthorized = shouldAutoAuthorize(createdAt);
        User user = buildUser(userId, deviceName, IdUtil.fastSimpleUUID(), IdUtil.fastSimpleUUID(),
                IdUtil.fastSimpleUUID() + IdUtil.fastSimpleUUID(), createdAt, autoAuthorized, request);

        try {
            userService.save(user);
        } catch (DuplicateKeyException ex) {
            User existing = userService.getById(userId);
            if (existing != null) {
                return existing;
            }
            throw ex;
        }
        log.info("账号库缺少 {}，已按同 ID 自动建号 (autoAuthorized={})", userId, autoAuthorized);
        initCurrencySafely(userId);
        return user;
    }

    private void initCurrencySafely(String userId) {
        try {
            userCurrencyService.ensureUserCurrency(userId);
        } catch (Exception ex) {
            log.warn("初始化新号货币行失败 userId={}", userId, ex);
        }
    }

    private void checkBanAndAuthorization(User user, boolean legacyErrorField) {
        if (Long.valueOf(1L).equals(user.getIsBanned())) {
            long currentTime = System.currentTimeMillis() / 1000L;
            long banEndTime = user.getBanEndTime() != null ? user.getBanEndTime() : 0L;
            if (banEndTime == 0L || currentTime < banEndTime) {
                Map<String, Object> banInfo = new LinkedHashMap<>();
                banInfo.put("user_id", user.getId());
                banInfo.put("end_date", banEndTime);
                banInfo.put("type", "account");
                if (banEndTime > 0L) {
                    long remaining = banEndTime - currentTime;
                    banInfo.put("remaining_seconds", remaining);
                    banInfo.put("remaining_days", remaining / 86400L);
                }

                Map<String, Object> body = new LinkedHashMap<>();
                if (legacyErrorField) {
                    body.put("error", "Account banned");
                    body.put("baninfo", banInfo);
                } else {
                    body.put("baninfo", banInfo);
                    body.put("user", user.getId());
                    body.put("end_date", banEndTime);
                    body.put("message", "账号已被封禁");
                }
                throw new ApiException(HttpStatus.NOT_ACCEPTABLE, body);
            }

            log.info("用户 {} 封禁已过期，自动解封", user.getId());
            user.setIsBanned(0L);
            user.setBanDuration(0L);
            user.setBanStartTime(0L);
            user.setBanEndTime(0L);
            userService.updateById(user);
        }

        if (Long.valueOf(0L).equals(user.getIsAuthorized())) {
            log.warn("账号 {} 未授权，阻止登录", user.getId());
            Map<String, Object> banInfo = new LinkedHashMap<>();
            banInfo.put("user_id", user.getId());
            banInfo.put("end_date", 0L);
            banInfo.put("type", "unauthorized");
            banInfo.put("message", "账号尚未授权，请联系管理员");

            Map<String, Object> body = new LinkedHashMap<>();
            if (legacyErrorField) {
                body.put("error", "Account not authorized");
                body.put("baninfo", banInfo);
            } else {
                body.put("baninfo", banInfo);
                body.put("user", user.getId());
                body.put("end_date", 0L);
                body.put("message", "账号未授权");
            }
            throw new ApiException(HttpStatus.NOT_ACCEPTABLE, body);
        }
    }

    private void applyLoginRequestMetadata(User user, HttpServletRequest request, boolean replaceUnknownDefaults) {
        user.setIpAddress(request.getRemoteAddr());
        String userAgent = request.getHeader("User-Agent");
        if (StrUtil.isNotBlank(userAgent)) {
            UserAgentParser.DeviceInfo info = UserAgentParser.parse(userAgent);
            user.setUserAgent(StrUtil.subPre(userAgent, 500));
            if (StrUtil.isBlank(user.getDeviceType()) || (replaceUnknownDefaults && "未知".equals(user.getDeviceType()))) {
                user.setDeviceType(info.deviceType());
            }
            if (StrUtil.isBlank(user.getDeviceModel()) || (replaceUnknownDefaults && "未知型号".equals(user.getDeviceModel()))) {
                user.setDeviceModel(info.deviceModel());
            }
            if (StrUtil.isBlank(user.getDeviceOs()) || (replaceUnknownDefaults && "Unknown OS".equals(user.getDeviceOs()))) {
                user.setDeviceOs(info.os());
            }
        }
        if (user.getPlatform() == null) {
            user.setPlatform("");
        }
    }

    private boolean shouldAutoAuthorize(long createdAt) {
        LaServerProperties.AutoAuth cfg = properties.getAutoAuth();
        if (StrUtil.isNotBlank(cfg.getConfigPath())) {
            File file = new File(cfg.getConfigPath());
            if (file.isFile()) {
                try {
                    JSONObject json = JSONUtil.readJSONObject(file, StandardCharsets.UTF_8);
                    boolean enabled = json.getBool("enabled", false);
                    long since = json.getLong("since", 0L);
                    return enabled && createdAt >= since;
                } catch (Exception ex) {
                    log.warn("读取 auto_auth.json 失败，回退使用 yml 配置: {}", cfg.getConfigPath(), ex);
                }
            }
        }
        return cfg.isEnabled() && createdAt >= cfg.getSince();
    }

    private String generateClientKey() {
        byte[] bytes = new byte[32];
        do {
            SECURE_RANDOM.nextBytes(bytes);
        } while (isFirst16BytesZero(bytes));
        return HexUtil.encodeHexStr(bytes);
    }

    private boolean isFirst16BytesZero(byte[] bytes) {
        for (int i = 0; i < 16; i++) {
            if (bytes[i] != 0) {
                return false;
            }
        }
        return true;
    }
}
