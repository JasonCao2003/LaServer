package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`iap_product`")
public class IAPProduct {

    @TableId(value = "`id`", type = IdType.INPUT)
    private String id;
    private String productType;
    private Long tier;
    private String name;
    private String description;
    private String icon;
    private Long soundId;
    private String currencyType;
    private Long currencyCount;
    private String currencyType2;
    private Long currencyCount2;
    private String unlocks;
    private String platforms;
    private Boolean giftable;
    private LocalDateTime createdAt;
}
