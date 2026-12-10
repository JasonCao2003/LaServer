package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`status_unlock_deleted`")
public class StatusUnlockDeleted {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String name;
    private Long deletedAt;
}
