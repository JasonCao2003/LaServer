package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`unlock_item`")
public class UnlockItem {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String name;
    private String unlockType;
    private Boolean ack;
    private Long createdAt;
}
