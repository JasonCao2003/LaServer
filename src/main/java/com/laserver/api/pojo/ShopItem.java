package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("`shop_item`")
public class ShopItem {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String name;
    private Long unlockid;
    private Long unlockCost;
    private String currencyType;
    private Boolean listed;
    private Long unlockDep;
    private Long visualDep;
    private Long x;
    private Long y;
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

    public Long getUnlockid() {
        return unlockid;
    }

    public void setUnlockid(Long unlockid) {
        this.unlockid = unlockid;
    }

    public Long getUnlockCost() {
        return unlockCost;
    }

    public void setUnlockCost(Long unlockCost) {
        this.unlockCost = unlockCost;
    }

    public String getCurrencyType() {
        return currencyType;
    }

    public void setCurrencyType(String currencyType) {
        this.currencyType = currencyType;
    }

    public Boolean getListed() {
        return listed;
    }

    public void setListed(Boolean listed) {
        this.listed = listed;
    }

    public Long getUnlockDep() {
        return unlockDep;
    }

    public void setUnlockDep(Long unlockDep) {
        this.unlockDep = unlockDep;
    }

    public Long getVisualDep() {
        return visualDep;
    }

    public void setVisualDep(Long visualDep) {
        this.visualDep = visualDep;
    }

    public Long getX() {
        return x;
    }

    public void setX(Long x) {
        this.x = x;
    }

    public Long getY() {
        return y;
    }

    public void setY(Long y) {
        this.y = y;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
