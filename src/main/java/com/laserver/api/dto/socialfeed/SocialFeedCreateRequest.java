package com.laserver.api.dto.socialfeed;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SocialFeedCreateRequest extends UserSessionRequest {

    private String poolType;
    private String poolName;
    private String message;
    private Map<String, Object> extraData;
    private Boolean commentsEnabled;
    private List<String> tags;
    @JsonProperty("private")
    private Boolean isPrivate;
}
