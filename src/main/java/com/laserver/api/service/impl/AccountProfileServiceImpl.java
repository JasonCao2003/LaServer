package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.profile.UserDataSyncRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.pojo.AppBadge;
import com.laserver.api.pojo.User;
import com.laserver.api.pojo.UserData;
import com.laserver.api.pojo.UserRank;
import com.laserver.api.service.AccountProfileService;
import com.laserver.api.service.AppBadgeService;
import com.laserver.api.service.UserDataService;
import com.laserver.api.service.UserRankService;
import com.laserver.api.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 账号资料与存档同步服务实现（迁移自 LaServer_PY get_rank/userdata/sync_user_data/get_app_badge_number/set_device_token）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountProfileServiceImpl implements AccountProfileService {

    private static final long DEFAULT_USERDATA_TIME = 1738138669L;
    private static final long DEFAULT_USERDATA_VERSION = 3L;
    private static final String DEFAULT_USERDATA_B64 =
            "eyJhY2hpZXZlbWVudHMiOnsiZGFpbHlfcXVlc3RzX2FjdGl2YXRlZCI6W2ZhbHNlLGZhbHNlLGZhbHNlLGZhbHNlXSwi"
                    + "ZGFpbHlfcXVlc3RzX2ludGVyYWN0aW9uX2Vwb2NoX3RpbWUiOjAsImRhaWx5X3F1ZXN0c19yZXdhcmRf"
                    + "Z2l2ZW4iOltmYWxzZSxmYWxzZSxmYWxzZSxmYWxzZV19LCJhdXRvc2F2ZV9zZXF1ZW5jZSI6eyJiZWF0"
                    + "X2NvdW50IjoxNn0sImVsZGVyX2l0ZW1faHBzIjpbNCwzLDRdLCJlbGRlcl9pdGVtX2lkcyI6WzQyNDc4"
                    + "NzgwMDksNzc2OTQ0MTk3LDg1MDE1NTg5M10sIm1lbnUiOnsiZW1vdGVfZ3JvdXBzIjpbeyJlbW90ZXMi"
                    + "Olt7ImlkIjoyMjUzOTMzODI0LCJsZXZlbCI6MSwidHlwZSI6MX0seyJpZCI6MCwibGV2ZWwiOjAsInR5"
                    + "cGUiOjB9LHsiaWQiOjMzMjUwMzQ4NDcsImxldmVsIjoxLCJ0eXBlIjoxfSx7ImlkIjowLCJsZXZlbCI6"
                    + "MCwidHlwZSI6MH0seyJpZCI6MzUzNjM3MjM2NiwibGV2ZWwiOjEsInR5cGUiOjF9LHsiaWQiOjAsImxl"
                    + "dmVsIjowLCJ0eXBlIjowfSx7ImlkIjoyMzUyNzEzMTAsImxldmVsIjoxLCJ0eXBlIjoxfSx7ImlkIjow"
                    + "LCJsZXZlbCI6MCwidHlwZSI6MH1dLCJuYW1lIjoiRmF2b3JpdGVzIiwidXNlckVkaXRlZCI6ZmFsc2V9"
                    + "XSwiZnJpZW5kQ29uc3RlbGxhdGlvblByZWZlcnJlZCI6dHJ1ZSwibmVzdFdlbGNvbWVMZXZlbCI6MH0s"
                    + "Im1pc2MiOnsicHJlZmVycmVkSG9tZUxldmVsIjowLCJzdWJtaXRUdXRvcmlhbEV2ZW50cyI6dHJ1ZX0s"
                    + "InJlY2VudF9jb2xsZWN0aWJsZXMiOlszMzI1MDM0ODQ3XSwicmV2ZWFsZWRRdWVzdFRpbWVzIjpbMCww"
                    + "LDAsMF0sInR1dG9yaWFsIjp7ImJyZWF0aCI6MCwiYnVkZHlSZXEiOjEsImRpdmUiOjAsImRpdmVNb3Zl"
                    + "IjoxLCJlZGl0bW9kZSI6MCwiZmYiOmZhbHNlLCJmb3JnZSI6MiwibGFzdEpvaW5SYW5kb21HYW1lVGlt"
                    + "ZSI6MzQ1MzI0MTcxMiwibGFzdFRlbGVwb3J0SG9tZVRpbWUiOjI5NjkxMzg0MTYsIm1lbW9yeVNocmlu"
                    + "ZXNWaWV3ZWQiOjAsIm1lbW9yeVNwZWxsc1ZpZXdlZCI6MCwibWVudSI6MSwic2hvcCI6MCwic2hvdXQi"
                    + "OjAsInNwYWNlU2hyaW5lc1ZpZXdlZCI6MCwic3BhY2VTcGVsbHNWaWV3ZWQiOjAsIndlYlJlbW90ZSI6"
                    + "MH19";

    private final UserService userService;
    private final UserRankService userRankService;
    private final UserDataService userDataService;
    private final AppBadgeService appBadgeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getRank(UserSessionRequest req) {
        User user = requireValidSession(req);
        UserRank rank = userRankService.lambdaQuery()
                .eq(UserRank::getUserId, user.getId())
                .one();
        if (rank == null) {
            rank = new UserRank();
            rank.setUserId(user.getId());
            rank.setSocialRank(0.0);
            rank.setIsShepherd(false);
            rank.setIsBeginner(false);
            rank.setCreatedAt(LocalDateTime.now());
            rank.setUpdatedAt(LocalDateTime.now());
            userRankService.save(rank);
        }

        Map<String, Object> setRank = new LinkedHashMap<>();
        setRank.put("social", rank.getSocialRank() != null ? rank.getSocialRank() : 0.0);
        setRank.put("is_shepherd", Boolean.TRUE.equals(rank.getIsShepherd()));
        setRank.put("is_beginner", Boolean.TRUE.equals(rank.getIsBeginner()));
        return Map.of("set_rank", setRank);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getUserData(UserDataSyncRequest req) {
        if (req == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        if (req.getUser() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required fields");
        }
        saveUserDataIfPresent(req.getUser(), req.getData(), req.getTime(), req.getVersion());
        return buildUserDataResponse(req.getUser());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> syncUserData(UserDataSyncRequest req) {
        if (req == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        if (req.getUser() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required fields");
        }

        User user = userService.getById(req.getUser());
        if (user == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, Map.of(
                    "error", "User not found",
                    "message", "用户不存在"
            ));
        }

        checkBanAndAuthorizationForSync(user);
        if (StrUtil.isNotBlank(req.getSession()) && !req.getSession().equals(user.getSession())) {
            log.warn("用户 {} 的 session 不匹配，继续处理存档同步", user.getId());
        }

        saveUserDataIfPresent(user.getId(), req.getData(), req.getTime(), req.getVersion());
        return buildUserDataResponse(user.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getAppBadgeNumber(UserSessionRequest req) {
        User user = requireValidSession(req);
        AppBadge badge = appBadgeService.lambdaQuery()
                .eq(AppBadge::getUserId, user.getId())
                .eq(AppBadge::getBadgeType, "general")
                .one();
        if (badge == null) {
            badge = new AppBadge();
            badge.setUserId(user.getId());
            badge.setBadgeNumber(0L);
            badge.setBadgeType("general");
            badge.setCreatedAt(LocalDateTime.now());
            badge.setUpdatedAt(LocalDateTime.now());
            appBadgeService.save(badge);
        }
        return Map.of("set_app_badge_number", badge.getBadgeNumber() != null ? badge.getBadgeNumber() : 0L);
    }

    @Override
    public Map<String, Object> setDeviceToken() {
        return Map.of();
    }

    private User requireValidSession(UserSessionRequest req) {
        if (req == null || req.getUser() == null || req.getSession() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        User user = userService.findByIdAndSession(req.getUser(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session or user not found");
        }
        return user;
    }

    private void checkBanAndAuthorizationForSync(User user) {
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
                body.put("baninfo", banInfo);
                body.put("user", user.getId());
                body.put("end_date", banEndTime);
                body.put("message", "账号已被封禁，无法同步数据");
                throw new ApiException(HttpStatus.NOT_FOUND, body);
            }
            user.setIsBanned(0L);
            user.setBanDuration(0L);
            user.setBanStartTime(0L);
            user.setBanEndTime(0L);
            userService.updateById(user);
        }

        if (Long.valueOf(0L).equals(user.getIsAuthorized())) {
            Map<String, Object> banInfo = new LinkedHashMap<>();
            banInfo.put("user_id", user.getId());
            banInfo.put("end_date", 0L);
            banInfo.put("type", "unauthorized");
            banInfo.put("message", "账号尚未授权，请联系管理员");

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("baninfo", banInfo);
            body.put("user", user.getId());
            body.put("end_date", 0L);
            body.put("message", "账号未授权，无法同步数据");
            throw new ApiException(HttpStatus.NOT_FOUND, body);
        }
    }

    private void saveUserDataIfPresent(String userId, String encodedData, Long clientTime, Long clientVersion) {
        if (StrUtil.isBlank(userId) || StrUtil.isBlank(encodedData)) {
            return;
        }
        UserData entity = new UserData();
        entity.setUserId(userId);
        entity.setData(encodedData);
        entity.setDataTime(clientTime != null ? clientTime : 0L);
        entity.setDataVersion(clientVersion != null ? clientVersion : DEFAULT_USERDATA_VERSION);
        entity.setUpdatedAt(System.currentTimeMillis() / 1000L);
        userDataService.saveOrUpdate(entity);
    }

    private Map<String, Object> buildUserDataResponse(String userId) {
        UserData saved = userDataService.getById(userId);
        Map<String, Object> userdata = new LinkedHashMap<>();
        if (saved != null && StrUtil.isNotBlank(saved.getData())) {
            userdata.put("time", saved.getDataTime() != null && saved.getDataTime() != 0L ? saved.getDataTime() : DEFAULT_USERDATA_TIME);
            userdata.put("version", saved.getDataVersion() != null && saved.getDataVersion() != 0L ? saved.getDataVersion() : DEFAULT_USERDATA_VERSION);
            userdata.put("data", saved.getData());
        } else {
            userdata.put("time", DEFAULT_USERDATA_TIME);
            userdata.put("version", DEFAULT_USERDATA_VERSION);
            userdata.put("data", DEFAULT_USERDATA_B64);
        }
        return Map.of("userdata", userdata);
    }
}
