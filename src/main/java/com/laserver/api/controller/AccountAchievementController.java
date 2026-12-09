package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface AccountAchievementController {

    @PostMapping("/account/get_achievement_stats_tracking")
    ResponseEntity<JsonNode> getAchievementStatsTracking(HttpServletRequest request);

    @PostMapping("/account/set_achievement_stats")
    ResponseEntity<JsonNode> setAchievementStats(HttpServletRequest request);

    @PostMapping("/account/get_achievements")
    ResponseEntity<JsonNode> getAchievements(HttpServletRequest request);

    @PostMapping("/account/get_achievement_stats")
    ResponseEntity<JsonNode> getAchievementStats(HttpServletRequest request);

    @PostMapping("/account/get_achievement_defs")
    ResponseEntity<JsonNode> getAchievementDefs(HttpServletRequest request);
}
