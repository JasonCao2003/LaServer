package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`item_dye`")
public class ItemDye {

    private String userId;
    private String unlockName;
    private String upgradeDye;
    private Long createdAt;
    private Long updatedAt;
}
