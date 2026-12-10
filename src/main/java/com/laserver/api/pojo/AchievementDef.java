package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`achievement_def`")
public class AchievementDef {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String achievementId;
    private String name;
    private String description;
    private String iconUrl;
    private String category;
    private Long points;
    private Boolean isSecret;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
