package com.laserver.api.dto.achievement;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SetAchievementStatsRequest extends UserSessionRequest {

    private List<AchievementStatItem> achievementStats;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AchievementStatItem {
        private String type;
        private Object value;
    }
}
