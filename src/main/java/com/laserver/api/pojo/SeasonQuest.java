package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`season_quest`")
public class SeasonQuest {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String date;
    private String dailyQuestDefId;
    private String statType;
    private Double startValue;
    private Boolean activated;
    private LocalDateTime createdAt;
}
