package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`generic_shop_def`")
public class GenericShopDef {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String shopName;
    private String name;
    private String icon;
    private String localizedName;
    private Long orderIndex;
    private Long cost;
    private String currencyType;
    private String eventName;
    private Long maxPerCycle;
    private String resetEvent;
    private String itemType;
    private String itemName;
    private Long itemCount;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
