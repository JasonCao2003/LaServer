package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`shop_cost_currency`")
public class ShopCostCurrency {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private Long shopId;
    private Long cost;
    private String currencyType;
    private Long index;
}
