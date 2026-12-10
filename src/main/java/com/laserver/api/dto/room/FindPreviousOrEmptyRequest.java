package com.laserver.api.dto.room;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FindPreviousOrEmptyRequest extends UserSessionRequest {

    private String serverVersion;
    private String clientVersion;
    private Boolean forceEmpty;
    private Long levelHash;
}
