package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`shop_item`")
public class ShopItem {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String name;
    private Long unlockid;
    private Long unlockCost;
    private String currencyType;
    private Boolean listed;
    private Long unlockDep;
    private Long visualDep;
    private Long x;
    private Long y;
    private LocalDateTime createdAt;
}
