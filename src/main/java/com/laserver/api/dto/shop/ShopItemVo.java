package com.laserver.api.dto.shop;

import lombok.Data;

@Data
public class ShopItemVo {

    private String name;
    private Long unlockid;
    private Long unlockCost;
    private String currencyType;
    private Boolean listed;
    private Long unlockDep;
    private Long visualDep;
    private Long x;
    private Long y;
}
