package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuestId() {
        return questId;
    }

    public void setQuestId(String questId) {
        this.questId = questId;
    }

    public String getStatType() {
        return statType;
    }

    public void setStatType(String statType) {
        this.statType = statType;
    }

    public String getStatCategory() {
        return statCategory;
    }

    public void setStatCategory(String statCategory) {
        this.statCategory = statCategory;
    }

    public Long getValue() {
        return value;
    }

    public void setValue(Long value) {
        this.value = value;
    }

    public String getUpdated() {
        return updated;
    }

    public void setUpdated(String updated) {
        this.updated = updated;
    }

    public Long getUpdatedEpoch() {
        return updatedEpoch;
    }

    public void setUpdatedEpoch(Long updatedEpoch) {
        this.updatedEpoch = updatedEpoch;
    }
}
