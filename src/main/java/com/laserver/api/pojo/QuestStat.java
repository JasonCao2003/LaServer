package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`quest_stat`")
public class QuestStat {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String questId;
    private String statType;
    private String statCategory;
    private Long value;
    private String updated;
    private Long updatedEpoch;
}
