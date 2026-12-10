package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`trust_activity_def`")
public class TrustActivityDef {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String activityId;
    private String activityName;
    private String description;
    private String activityType;
    private Long requiredLevel;
    private Long rewardPoints;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
