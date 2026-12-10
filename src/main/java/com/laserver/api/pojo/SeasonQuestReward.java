package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`season_quest_reward`")
public class SeasonQuestReward {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String date;
    private String dailyQuestDefId;
    private Boolean rewarded;
    private LocalDateTime createdAt;
}
