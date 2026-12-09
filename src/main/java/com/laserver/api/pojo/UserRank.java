package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("`user_rank`")
public class UserRank {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private Double socialRank;
    private Boolean isShepherd;
    private Boolean isBeginner;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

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

    public Double getSocialRank() {
        return socialRank;
    }

    public void setSocialRank(Double socialRank) {
        this.socialRank = socialRank;
    }

    public Boolean getIsShepherd() {
        return isShepherd;
    }

    public void setIsShepherd(Boolean isShepherd) {
        this.isShepherd = isShepherd;
    }

    public Boolean getIsBeginner() {
        return isBeginner;
    }

    public void setIsBeginner(Boolean isBeginner) {
        this.isBeginner = isBeginner;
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
