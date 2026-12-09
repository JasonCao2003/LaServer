package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface AccountClientConfigController {

    @PostMapping("/account/get_motd")
    ResponseEntity<JsonNode> getMotd(HttpServletRequest request);

    @PostMapping("/account/device_capabilities/lookup")
    ResponseEntity<JsonNode> lookupDeviceCapabilities(HttpServletRequest request);

    @PostMapping("/account/get_latest_build_version")
    ResponseEntity<JsonNode> getLatestBuildVersion(HttpServletRequest request);

    @PostMapping("/account/get_vars")
    ResponseEntity<JsonNode> getVars(HttpServletRequest request);

    @PostMapping("/account/support/has_reply")
    ResponseEntity<JsonNode> supportHasReply(HttpServletRequest request);

    @PostMapping("/account/get_questionnaires")
    ResponseEntity<JsonNode> getQuestionnaires(HttpServletRequest request);

    @PostMapping("/account/get_surveys")
    ResponseEntity<JsonNode> getSurveys(HttpServletRequest request);

    @PostMapping("/account/star/get")
    ResponseEntity<JsonNode> getStarTags(HttpServletRequest request);

    @PostMapping("/account/get_event_schedule")
    ResponseEntity<JsonNode> getEventSchedule(HttpServletRequest request);

    @PostMapping("/account/get_questionnaire_groups")
    ResponseEntity<JsonNode> getQuestionnaireGroups(HttpServletRequest request);

    @PostMapping("/account/get_map_defs")
    ResponseEntity<JsonNode> getMapDefs(HttpServletRequest request);

    @PostMapping("/account/get_video_defs")
    ResponseEntity<JsonNode> getVideoDefs(HttpServletRequest request);

    @PostMapping("/account/get_radiance_spawn_defs")
    ResponseEntity<JsonNode> getRadianceSpawnDefs(HttpServletRequest request);

    @PostMapping("/account/remote_config/upload")
    ResponseEntity<JsonNode> uploadRemoteConfig(HttpServletRequest request);

    @PostMapping("/account/translate")
    ResponseEntity<JsonNode> translate(HttpServletRequest request);
}
