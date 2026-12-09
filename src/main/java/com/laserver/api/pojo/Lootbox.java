package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("`lootbox`")
public class Lootbox {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String lootboxId;
    private String lootboxType;
    private Long quantity;
    private Long acquiredAt;
    private Long expiresAt;
    private Boolean opened;
    private LocalDateTime createdAt;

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

    public String getLootboxId() {
        return lootboxId;
    }

    public void setLootboxId(String lootboxId) {
        this.lootboxId = lootboxId;
    }

    public String getLootboxType() {
        return lootboxType;
    }

    public void setLootboxType(String lootboxType) {
        this.lootboxType = lootboxType;
    }

    public Long getQuantity() {
        return quantity;
    }

    public void setQuantity(Long quantity) {
        this.quantity = quantity;
    }

    public Long getAcquiredAt() {
        return acquiredAt;
    }

    public void setAcquiredAt(Long acquiredAt) {
        this.acquiredAt = acquiredAt;
    }

    public Long getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Long expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Boolean getOpened() {
        return opened;
    }

    public void setOpened(Boolean opened) {
        this.opened = opened;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
