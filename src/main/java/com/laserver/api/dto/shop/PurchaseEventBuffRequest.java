package com.laserver.api.dto.shop;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchaseEventBuffRequest extends UserSessionRequest {

    private Object buffId;
    private Object eventBuffId;
    private String buffName;
    private String itemName;
    private String name;
}
