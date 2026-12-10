package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`trust_group_def`")
public class TrustGroupDef {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String groupId;
    private String groupName;
    private String description;
    private Long minTrustLevel;
    private Long maxMembers;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
