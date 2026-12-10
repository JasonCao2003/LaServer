package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`default_unlock_config`")
public class DefaultUnlockConfig {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String name;
    private String unlockType;
    private Boolean defaultAck;
    private Long defaultUnlockedAt;
    private String description;
    private LocalDateTime createdAt;
}
