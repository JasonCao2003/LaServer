package com.laserver.api.dto.shop;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchaseGenericShopItemRequest extends UserSessionRequest {

    private Long id;
    private Long itemId;
    private Long shopItemId;
    private Long genericShopItemId;
    private Long unlockId;
    private String name;
    private String shopItemName;
    private String defName;
    private String itemName;
    private String consumableName;
    private Object consumableId;
}
