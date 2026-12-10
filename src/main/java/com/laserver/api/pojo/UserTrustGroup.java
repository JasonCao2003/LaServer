package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`user_trust_group`")
public class UserTrustGroup {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String groupId;
    private Long trustLevel;
    private LocalDateTime joinedAt;
    private Boolean isActive;
}
