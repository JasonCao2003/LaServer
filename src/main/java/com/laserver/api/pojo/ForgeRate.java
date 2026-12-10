package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`forge_rate`")
public class ForgeRate {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String sourceType;
    private Long currentTier;
    private Long currentLevel;
    private Double tierCompletion;
    private Double levelCompletion;
    private Long levelTierIndex;
    private Long levelTierCount;
    private Boolean resetAcknowledged;
    private Boolean enabled;
    private LocalDateTime lastUpdated;
}
