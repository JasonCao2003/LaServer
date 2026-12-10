package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`achievement`")
public class Achievement {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String achievementId;
    private String achievementName;
    private String achievementDescription;
    private Long unlockedAt;
    private Long progress;
    private Boolean completed;
    private LocalDateTime createdAt;
}
