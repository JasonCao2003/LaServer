package com.laserver.api.dto.relationship;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FriendPageQueryRequest extends UserSessionRequest {

    private Integer pageMax;
    private Integer pageOffset;
    private List<String> players;
    private Integer max;
    private Integer sortVer;
}
