package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`resource_token`")
public class ResourceToken {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String token;
    private String host;
    private String prefix;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
}
