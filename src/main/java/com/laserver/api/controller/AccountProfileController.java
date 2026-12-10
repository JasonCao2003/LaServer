package com.laserver.api.controller;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.profile.UserDataSyncRequest;
import com.laserver.api.service.AccountProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "账号资料与存档", description = "用户等级、存档读取同步、角标与设备 Token 接口")
@RestController
@RequiredArgsConstructor
public class AccountProfileController {

    private final AccountProfileService accountProfileService;

    @Operation(summary = "获取用户社交等级")
    @PostMapping("/account/get_rank")
    public ResponseEntity<Map<String, Object>> getRank(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountProfileService.getRank(req));
    }

    @Operation(summary = "获取（并按需保存）用户存档")
    @PostMapping("/account/userdata")
    public ResponseEntity<Map<String, Object>> getUserData(
            @RequestBody(required = false) UserDataSyncRequest req) {
        return ResponseEntity.ok(accountProfileService.getUserData(req));
    }

    @Operation(summary = "同步用户存档")
    @PostMapping("/account/sync_user_data")
    public ResponseEntity<Map<String, Object>> syncUserData(
            @RequestBody(required = false) UserDataSyncRequest req) {
        return ResponseEntity.ok(accountProfileService.syncUserData(req));
    }

    @Operation(summary = "获取应用角标数量")
    @PostMapping("/account/get_app_badge_number")
    public ResponseEntity<Map<String, Object>> getAppBadgeNumber(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountProfileService.getAppBadgeNumber(req));
    }

    @Operation(summary = "设置推送设备 Token")
    @PostMapping("/account/set_device_token")
    public ResponseEntity<Map<String, Object>> setDeviceToken() {
        return ResponseEntity.ok(accountProfileService.setDeviceToken());
    }
}
