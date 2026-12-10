package com.laserver.api.dto.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CollectPickupBatchRequest extends UserSessionRequest {

    private String levelId;
    private List<Object> pickupIds;
    private List<Object> globalPickupIds;
}
