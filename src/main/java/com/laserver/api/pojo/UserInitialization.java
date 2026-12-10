package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`user_initialization`")
public class UserInitialization {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private Boolean isInitialized;
    private Long createdAt;
    private Long updatedAt;
}
