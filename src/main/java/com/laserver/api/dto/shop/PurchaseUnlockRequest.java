package com.laserver.api.dto.shop;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchaseUnlockRequest extends UserSessionRequest {

    private String name;
    private String type;
    private Boolean ack;
    private Long cost;
    private Long unlockId;
}
