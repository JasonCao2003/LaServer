package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public Long getCurrentTier() {
        return currentTier;
    }

    public void setCurrentTier(Long currentTier) {
        this.currentTier = currentTier;
    }

    public Long getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(Long currentLevel) {
        this.currentLevel = currentLevel;
    }

    public Double getTierCompletion() {
        return tierCompletion;
    }

    public void setTierCompletion(Double tierCompletion) {
        this.tierCompletion = tierCompletion;
    }

    public Double getLevelCompletion() {
        return levelCompletion;
    }

    public void setLevelCompletion(Double levelCompletion) {
        this.levelCompletion = levelCompletion;
    }

    public Long getLevelTierIndex() {
        return levelTierIndex;
    }

    public void setLevelTierIndex(Long levelTierIndex) {
        this.levelTierIndex = levelTierIndex;
    }

    public Long getLevelTierCount() {
        return levelTierCount;
    }

    public void setLevelTierCount(Long levelTierCount) {
        this.levelTierCount = levelTierCount;
    }

    public Boolean getResetAcknowledged() {
        return resetAcknowledged;
    }

    public void setResetAcknowledged(Boolean resetAcknowledged) {
        this.resetAcknowledged = resetAcknowledged;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
