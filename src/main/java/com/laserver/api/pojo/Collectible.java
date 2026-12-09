package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("`collectible`")
public class Collectible {

    @TableId(value = "`row_id`", type = IdType.AUTO)
    private Long rowId;
    private String id;
    private String userId;
    private Boolean used;
    private Boolean candleSpace;
    private Boolean carrying;
    private Long level;
    private Long permanentLevel;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getRowId() {
        return rowId;
    }

    public void setRowId(Long rowId) {
        this.rowId = rowId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Boolean getUsed() {
        return used;
    }

    public void setUsed(Boolean used) {
        this.used = used;
    }

    public Boolean getCandleSpace() {
        return candleSpace;
    }

    public void setCandleSpace(Boolean candleSpace) {
        this.candleSpace = candleSpace;
    }

    public Boolean getCarrying() {
        return carrying;
    }

    public void setCarrying(Boolean carrying) {
        this.carrying = carrying;
    }

    public Long getLevel() {
        return level;
    }

    public void setLevel(Long level) {
        this.level = level;
    }

    public Long getPermanentLevel() {
        return permanentLevel;
    }

    public void setPermanentLevel(Long permanentLevel) {
        this.permanentLevel = permanentLevel;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
