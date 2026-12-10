package com.laserver.api.dto.quest;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaimWorldQuestRequest extends UserSessionRequest {

    private String name;
    private Double bonusPercent;
    private String rewardEventName;
}
