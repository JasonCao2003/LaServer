package com.laserver.api.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.laserver.api.config.LaServerProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.pojo.User;
import com.laserver.api.service.TrustService;
import com.laserver.api.service.UserCurrencyService;
import com.laserver.api.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 信任与风控上限服务实现（对应 LaServer_PY service/trust/*）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TrustServiceImpl implements TrustService {

    private static final String AUTO_AUTH_MARK = "AUTO_AUTH";

    private final UserService userService;
    private final UserCurrencyService userCurrencyService;
    private final LaServerProperties properties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getCapped(UserSessionRequest req, String remoteIp, String userAgent) {
        String userId = req != null ? StrUtil.trim(req.resolveUserId()) : null;
        if (StrUtil.isNotBlank(userId)) {
            ensureAccount(userId, remoteIp, userAgent);
        }
        return Map.of("capped_activities", List.of(), "capped", List.of());
    }

    @Override
    public Map<String, Object> getTrust() {
        return Map.of("npcs", List.of(), "players", List.of());
    }

    private void ensureAccount(String userId, String remoteIp, String userAgent) {
        if (userService.getById(userId) != null) {
            return;
        }
        long now = System.currentTimeMillis() / 1000L;
        LaServerProperties.AutoAuth autoCfg = properties.getAutoAuth();
        boolean autoAuthorized = autoCfg != null && autoCfg.isEnabled() && now >= autoCfg.getSince();

        User user = new User();
        user.setId(userId);
        user.setDevice("Unknown Device");
        user.setDeviceIdentifier(IdUtil.fastSimpleUUID());
        user.setSession(autoAuthorized ? IdUtil.fastSimpleUUID() : "UNAUTH_" + IdUtil.fastSimpleUUID().substring(0, 25));
        user.setRecoveryToken(IdUtil.fastSimpleUUID() + IdUtil.fastSimpleUUID());
        user.setPlatform("");
        user.setIpAddress(StrUtil.blankToDefault(remoteIp, "0.0.0.0"));
        user.setIsAuthorized(autoAuthorized ? 1L : 0L);
        user.setRemark(autoAuthorized ? AUTO_AUTH_MARK : "");
        user.setCreatedAt(now);
        user.setDeviceName("Unknown Device");
        user.setDeviceType("Unknown");
        user.setDeviceModel("Unknown Model");
        user.setDeviceOs("Unknown OS");
        user.setUserAgent(StrUtil.subPre(StrUtil.nullToEmpty(userAgent), 500));
        userService.save(user);

        userCurrencyService.ensureUserCurrency(userId);
        log.info("get_capped 自动建号: {} (autoAuthorized={})", userId, autoAuthorized);
    }
}
