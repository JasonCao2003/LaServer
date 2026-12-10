package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`user_checkpoint`")
public class UserCheckpoint {

    @TableId(value = "`user_id`", type = IdType.INPUT)
    private String userId;
    private String checkpoints;
}
