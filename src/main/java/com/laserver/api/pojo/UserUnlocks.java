package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`user_unlocks`")
public class UserUnlocks {

    @TableId(value = "`user_id`", type = IdType.INPUT)
    private String userId;
    private String unlocks;
}
