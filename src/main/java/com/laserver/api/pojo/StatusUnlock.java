package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`status_unlock`")
public class StatusUnlock {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String name;
    private String unlockType;
    private Boolean ack;
    private Long unlockedAt;
    private LocalDateTime createdAt;
}
