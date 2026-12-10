package com.laserver.api.dto.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CollectCollectibleRequest extends UserSessionRequest {

    private String name;
    private Boolean carrying;
}
