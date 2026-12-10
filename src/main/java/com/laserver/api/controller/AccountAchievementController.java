package com.laserver.api.controller;

import com.laserver.api.dto.achievement.SetAchievementStatsRequest;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.service.AccountAchievementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "账号成就", description = "成就列表、成就定义与成就统计接口")
@RestController
@RequiredArgsConstructor
public class AccountAchievementController {

    private final AccountAchievementService accountAchievementService;

    @Operation(summary = "获取成就统计追踪")
    @PostMapping("/account/get_achievement_stats_tracking")
    public ResponseEntity<Map<String, Object>> getAchievementStatsTracking(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountAchievementService.getAchievementStatsTracking(req));
    }

    @Operation(summary = "上报并更新成就统计")
    @PostMapping("/account/set_achievement_stats")
    public ResponseEntity<Map<String, Object>> setAchievementStats(
            @RequestBody(required = false) SetAchievementStatsRequest req) {
        return ResponseEntity.ok(accountAchievementService.setAchievementStats(req));
    }

    @Operation(summary = "获取账号成就列表")
    @PostMapping("/account/get_achievements")
    public ResponseEntity<Map<String, Object>> getAchievements(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountAchievementService.getAchievements(req));
    }

    @Operation(summary = "获取账号成就统计")
    @PostMapping("/account/get_achievement_stats")
    public ResponseEntity<Map<String, Object>> getAchievementStats(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountAchievementService.getAchievementStats(req));
    }

    @Operation(summary = "获取成就定义")
    @PostMapping("/account/get_achievement_defs")
    public ResponseEntity<Map<String, Object>> getAchievementDefs(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountAchievementService.getAchievementDefs(req));
    }
}
