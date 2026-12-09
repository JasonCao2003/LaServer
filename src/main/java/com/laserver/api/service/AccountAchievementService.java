package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountAchievementService {

    /**
     * {@code POST /account/get_achievement_stats_tracking}
     */
    ResponseEntity<JsonNode> getAchievementStatsTracking(ApiRequest request);

    /**
     * {@code POST /account/set_achievement_stats}
     */
    ResponseEntity<JsonNode> setAchievementStats(ApiRequest request);

    /**
     * {@code POST /account/get_achievements}
     */
    ResponseEntity<JsonNode> getAchievements(ApiRequest request);

    /**
     * {@code POST /account/get_achievement_stats}
     */
    ResponseEntity<JsonNode> getAchievementStats(ApiRequest request);

    /**
     * {@code POST /account/get_achievement_defs}
     */
    ResponseEntity<JsonNode> getAchievementDefs(ApiRequest request);
}
