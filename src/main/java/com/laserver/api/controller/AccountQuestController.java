package com.laserver.api.controller;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.quest.ClaimWorldQuestRequest;
import com.laserver.api.dto.quest.SeasonQuestActionRequest;
import com.laserver.api.service.AccountQuestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "账号任务与季节", description = "季节开始/结算、季节任务与世界任务奖励接口")
@RestController
@RequiredArgsConstructor
public class AccountQuestController {

    private final AccountQuestService accountQuestService;

    @Operation(summary = "获取每日任务（旧版兼容）")
    @PostMapping("/account/get_daily_quests")
    public ResponseEntity<Map<String, Object>> getDailyQuests() {
        return ResponseEntity.ok(accountQuestService.getDailyQuests());
    }

    @Operation(summary = "获取每周任务（旧版兼容）")
    @PostMapping("/account/get_weekly_quests")
    public ResponseEntity<Map<String, Object>> getWeeklyQuests() {
        return ResponseEntity.ok(accountQuestService.getWeeklyQuests());
    }

    @Operation(summary = "获取季节任务 v2（旧版兼容）")
    @PostMapping("/account/get_season_quests_v2")
    public ResponseEntity<Map<String, Object>> getSeasonQuestsV2() {
        return ResponseEntity.ok(accountQuestService.getSeasonQuestsV2());
    }

    @Operation(summary = "获取季卡定义（旧版兼容）")
    @PostMapping("/account/get_season_pass_defs")
    public ResponseEntity<Map<String, Object>> getSeasonPassDefs() {
        return ResponseEntity.ok(accountQuestService.getSeasonPassDefs());
    }

    @Operation(summary = "获取任务定义表")
    @PostMapping(value = "/account/quest/get_quest_defs", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getQuestDefs() {
        return ResponseEntity.ok(accountQuestService.getQuestDefs());
    }

    @Operation(summary = "季节结算与货币转换")
    @PostMapping("/account/season_finalize")
    public ResponseEntity<Map<String, Object>> seasonFinalize(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountQuestService.seasonFinalize(req));
    }

    @Operation(summary = "季节开启检查")
    @PostMapping("/account/season_start")
    public ResponseEntity<Map<String, Object>> seasonStart(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountQuestService.seasonStart(req));
    }

    @Operation(summary = "激活季节/每日任务")
    @PostMapping("/account/activate_season_quest")
    public ResponseEntity<Map<String, Object>> activateSeasonQuest(
            @RequestBody(required = false) SeasonQuestActionRequest req) {
        return ResponseEntity.ok(accountQuestService.activateSeasonQuest(req));
    }

    @Operation(summary = "领取季节/每日任务奖励")
    @PostMapping("/account/claim_season_quest_reward")
    public ResponseEntity<Map<String, Object>> claimSeasonQuestReward(
            @RequestBody(required = false) SeasonQuestActionRequest req) {
        return ResponseEntity.ok(accountQuestService.claimSeasonQuestReward(req));
    }

    @Operation(summary = "获取当日季节/每日任务列表")
    @PostMapping("/account/get_season_quests")
    public ResponseEntity<Map<String, Object>> getSeasonQuests(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountQuestService.getSeasonQuests(req));
    }

    @Operation(summary = "获取账号世界任务状态")
    @PostMapping("/account/get_account_world_quests")
    public ResponseEntity<Map<String, Object>> getAccountWorldQuests(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountQuestService.getAccountWorldQuests(req));
    }

    @Operation(summary = "领取世界任务奖励")
    @PostMapping("/account/claim_quest_reward")
    public ResponseEntity<Map<String, Object>> claimQuestReward(
            @RequestBody(required = false) ClaimWorldQuestRequest req) {
        return ResponseEntity.ok(accountQuestService.claimQuestReward(req));
    }
}
