package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountAchievementOperations {

    /**
     * {@code POST /account/get_achievement_stats_tracking}
     */
    ResponseEntity<JsonNode> getAchievementStatsTracking(LegacyApiRequest request);

    /**
     * {@code POST /account/set_achievement_stats}
     */
    ResponseEntity<JsonNode> setAchievementStats(LegacyApiRequest request);

    /**
     * {@code POST /account/get_achievements}
     */
    ResponseEntity<JsonNode> getAchievements(LegacyApiRequest request);

    /**
     * {@code POST /account/get_achievement_stats}
     */
    ResponseEntity<JsonNode> getAchievementStats(LegacyApiRequest request);

    /**
     * {@code POST /account/get_achievement_defs}
     */
    ResponseEntity<JsonNode> getAchievementDefs(LegacyApiRequest request);
}
