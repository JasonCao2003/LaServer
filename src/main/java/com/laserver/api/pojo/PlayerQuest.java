package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`player_quest`")
public class PlayerQuest {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String questName;
    private String questId;
    private String questStatus;
    private Long startTime;
    private Long expiryTime;
    private String status;
    private LocalDateTime createdAt;
}
