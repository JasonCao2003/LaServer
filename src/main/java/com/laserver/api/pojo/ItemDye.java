package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.TableName;

@TableName("`item_dye`")
public class ItemDye {

    private String userId;
    private String unlockName;
    private String upgradeDye;
    private Long createdAt;
    private Long updatedAt;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUnlockName() {
        return unlockName;
    }

    public void setUnlockName(String unlockName) {
        this.unlockName = unlockName;
    }

    public String getUpgradeDye() {
        return upgradeDye;
    }

    public void setUpgradeDye(String upgradeDye) {
        this.upgradeDye = upgradeDye;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    public Long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
