package com.laserver.api.dto.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ConsumeItemRequest extends UserSessionRequest {

    private Object consumableId;
    private String consumableName;
    private String itemName;
    private String name;
    private Integer consumableCount;
}
