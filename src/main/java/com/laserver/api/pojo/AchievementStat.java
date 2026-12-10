package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`achievement_stat`")
public class AchievementStat {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String statType;
    private Long value;
    private Long updatedAt;
    private LocalDateTime createdAt;
}
