package com.laserver.api.controller;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.config.DeviceCapabilitiesLookupRequest;
import com.laserver.api.service.AccountClientConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "客户端配置与状态", description = "MOTD、设备能力、版本、活动日程、地图与视频定义等接口")
@RestController
@RequiredArgsConstructor
public class AccountClientConfigController {

    private final AccountClientConfigService clientConfigService;

    @Operation(summary = "获取每日消息 (MOTD)")
    @PostMapping("/account/get_motd")
    public ResponseEntity<Map<String, Object>> getMotd() {
        return ResponseEntity.ok(clientConfigService.getMotd());
    }

    @Operation(summary = "查询设备能力与授权状态")
    @PostMapping("/account/device_capabilities/lookup")
    public ResponseEntity<Map<String, Object>> lookupDeviceCapabilities(
            @RequestBody(required = false) DeviceCapabilitiesLookupRequest req) {
        return ResponseEntity.ok(clientConfigService.lookupDeviceCapabilities(req));
    }

    @Operation(summary = "获取最新构建版本")
    @PostMapping("/account/get_latest_build_version")
    public ResponseEntity<Map<String, Object>> getLatestBuildVersion(HttpServletRequest request) {
        return ResponseEntity.ok(clientConfigService.getLatestBuildVersion(request));
    }

    @Operation(summary = "获取服务端全局开关变量")
    @PostMapping("/account/get_vars")
    public ResponseEntity<Map<String, Object>> getVars() {
        return ResponseEntity.ok(clientConfigService.getVars());
    }

    @Operation(summary = "检查客服回复状态")
    @PostMapping("/account/support/has_reply")
    public ResponseEntity<Map<String, Object>> supportHasReply(
            @RequestBody(required = false) UserSessionRequest req,
            HttpServletRequest request) {
        return ResponseEntity.ok(clientConfigService.supportHasReply(req, request));
    }

    @Operation(summary = "获取问卷列表")
    @PostMapping("/account/get_questionnaires")
    public ResponseEntity<Map<String, Object>> getQuestionnaires(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(clientConfigService.getQuestionnaires(req));
    }

    @Operation(summary = "获取调查问卷")
    @PostMapping("/account/get_surveys")
    public ResponseEntity<Map<String, Object>> getSurveys(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(clientConfigService.getSurveys(req));
    }

    @Operation(summary = "获取星标标签定义与用户链接")
    @PostMapping("/account/star/get")
    public ResponseEntity<Map<String, Object>> getStarTags(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(clientConfigService.getStarTags(req));
    }

    @Operation(summary = "获取活动日程")
    @PostMapping("/account/get_event_schedule")
    public ResponseEntity<Map<String, Object>> getEventSchedule(HttpServletRequest request) {
        return ResponseEntity.ok(clientConfigService.getEventSchedule(request));
    }

    @Operation(summary = "获取问卷分组")
    @PostMapping("/account/get_questionnaire_groups")
    public ResponseEntity<Map<String, Object>> getQuestionnaireGroups() {
        return ResponseEntity.ok(clientConfigService.getQuestionnaireGroups());
    }

    @Operation(summary = "获取地图定义")
    @PostMapping(value = "/account/get_map_defs", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getMapDefs() {
        return ResponseEntity.ok(clientConfigService.getMapDefs());
    }

    @Operation(summary = "获取视频定义与排期")
    @PostMapping("/account/get_video_defs")
    public ResponseEntity<Map<String, Object>> getVideoDefs(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(clientConfigService.getVideoDefs(req));
    }

    @Operation(summary = "获取光辉刷新点定义")
    @PostMapping(value = "/account/get_radiance_spawn_defs", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getRadianceSpawnDefs() {
        return ResponseEntity.ok(clientConfigService.getRadianceSpawnDefs());
    }

    @Operation(summary = "上传远程配置")
    @PostMapping("/account/remote_config/upload")
    public ResponseEntity<Map<String, Object>> uploadRemoteConfig(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(clientConfigService.uploadRemoteConfig(req));
    }

    @Operation(summary = "翻译接口占位")
    @PostMapping("/account/translate")
    public ResponseEntity<Map<String, Object>> translate() {
        return ResponseEntity.ok(clientConfigService.translate());
    }
}
