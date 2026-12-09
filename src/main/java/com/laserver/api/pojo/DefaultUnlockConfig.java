package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("`default_unlock_config`")
public class DefaultUnlockConfig {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String name;
    private String unlockType;
    private Boolean defaultAck;
    private Long defaultUnlockedAt;
    private String description;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnlockType() {
        return unlockType;
    }

    public void setUnlockType(String unlockType) {
        this.unlockType = unlockType;
    }

    public Boolean getDefaultAck() {
        return defaultAck;
    }

    public void setDefaultAck(Boolean defaultAck) {
        this.defaultAck = defaultAck;
    }

    public Long getDefaultUnlockedAt() {
        return defaultUnlockedAt;
    }

    public void setDefaultUnlockedAt(Long defaultUnlockedAt) {
        this.defaultUnlockedAt = defaultUnlockedAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
