package com.laserver.api.dto.quest;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class QuestUpdateRequest extends UserSessionRequest {

    private String questId;
    private Boolean collect;
    private String status;
}
