package com.laserver.api.controller;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.quest.QuestCreateRequest;
import com.laserver.api.dto.quest.QuestNamesRequest;
import com.laserver.api.dto.quest.QuestUpdateRequest;
import com.laserver.api.service.QuestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "任务服务", description = "每日/季节任务排期、创建、进度查询与领奖接口")
@RestController
@RequiredArgsConstructor
public class QuestController {

    private final QuestService questService;

    @Operation(summary = "检查任务是否已完成过")
    @PostMapping("/service/quest/api/v1/check_for_previous_completion")
    public ResponseEntity<Map<String, Object>> checkForPreviousCompletion(
            @RequestBody(required = false) QuestNamesRequest req) {
        return ResponseEntity.ok(questService.checkForPreviousCompletion(req));
    }

    @Operation(summary = "按状态分组获取玩家任务")
    @PostMapping("/service/quest/api/v1/get_player_quests")
    public ResponseEntity<Map<String, Object>> getPlayerQuests(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(questService.getPlayerQuests(req));
    }

    @Operation(summary = "按名称批量查询玩家任务")
    @PostMapping("/service/quest/api/v1/get_player_quests_by_name")
    public ResponseEntity<Map<String, Object>> getPlayerQuestsByName(
            @RequestBody(required = false) QuestNamesRequest req) {
        return ResponseEntity.ok(questService.getPlayerQuestsByName(req));
    }

    @Operation(summary = "获取每日任务排期")
    @PostMapping("/service/quest/api/v1/get_quest_schedule")
    public ResponseEntity<Map<String, Object>> getQuestSchedule() {
        return ResponseEntity.ok(questService.getQuestSchedule());
    }

    @Operation(summary = "接取并创建任务")
    @PostMapping("/service/quest/api/v1/create")
    public ResponseEntity<Map<String, Object>> questCreate(
            @RequestBody(required = false) QuestCreateRequest req) {
        return ResponseEntity.ok(questService.questCreate(req));
    }

    @Operation(summary = "更新任务状态或领取奖励")
    @PostMapping("/service/quest/api/v1/update_quest")
    public ResponseEntity<Map<String, Object>> questUpdate(
            @RequestBody(required = false) QuestUpdateRequest req) {
        return ResponseEntity.ok(questService.questUpdate(req));
    }
}
