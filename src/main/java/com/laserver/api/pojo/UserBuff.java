package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`user_buff`")
public class UserBuff {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String buffId;
    private String buffType;
    private Double value;
    private Long duration;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
}
