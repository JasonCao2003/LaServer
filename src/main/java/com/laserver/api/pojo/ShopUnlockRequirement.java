package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`shop_unlock_requirement`")
public class ShopUnlockRequirement {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private Long shopId;
    private String requirement;
    private Long index;
}
