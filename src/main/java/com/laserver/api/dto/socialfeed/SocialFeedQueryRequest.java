package com.laserver.api.dto.socialfeed;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SocialFeedQueryRequest extends UserSessionRequest {

    private Object poolType;
    private Object poolTypes;
    private Object poolName;
    private Object poolNames;
    private Object levelId;
    private Map<String, Object> searchArea;
    private Integer skip;
    private Integer batchSize;
    private Integer count;
    private Integer nPublic;
    private Integer nFriends;
    private Integer nRandom;
}
