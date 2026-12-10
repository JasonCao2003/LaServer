package com.laserver.api.dto.shop;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchaseSpiritShopItemRequest extends UserSessionRequest {

    private Long unlockId;
    private String itemName;
    private Long spiritId;
    private Boolean csEnd;
}
