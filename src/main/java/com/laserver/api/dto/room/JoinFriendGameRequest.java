package com.laserver.api.dto.room;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class JoinFriendGameRequest extends UserSessionRequest {

    private String friendId;
    private String clientChangelist;
    private String publicIp;
    private String privateIp;
    private Integer port;
    private Long level;
    private Long levelHash;
    private Integer clientVersion;
    private Long eventId;
}
