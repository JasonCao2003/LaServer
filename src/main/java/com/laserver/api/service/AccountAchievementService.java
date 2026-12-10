package com.laserver.api.service;

import com.laserver.api.dto.achievement.SetAchievementStatsRequest;
import com.laserver.api.dto.common.UserSessionRequest;

import java.util.Map;

public interface AccountAchievementService {

    /**
     * {@code POST /account/get_achievement_stats_tracking}
     */
    Map<String, Object> getAchievementStatsTracking(UserSessionRequest req);

    /**
     * {@code POST /account/set_achievement_stats}
     */
    Map<String, Object> setAchievementStats(SetAchievementStatsRequest req);

    /**
     * {@code POST /account/get_achievements}
     */
    Map<String, Object> getAchievements(UserSessionRequest req);

    /**
     * {@code POST /account/get_achievement_stats}
     */
    Map<String, Object> getAchievementStats(UserSessionRequest req);

    /**
     * {@code POST /account/get_achievement_defs}
     */
    Map<String, Object> getAchievementDefs(UserSessionRequest req);
}
