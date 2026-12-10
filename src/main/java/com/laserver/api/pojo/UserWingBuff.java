package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`user_wing_buff`")
public class UserWingBuff {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String name;
    private Boolean collected;
    private Boolean deposited;
    private Long lastConversion;
    private Long depositId;
    private Long createdAt;
    private Long updatedAt;
}
