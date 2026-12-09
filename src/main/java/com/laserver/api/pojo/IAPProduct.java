package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("`iap_product`")
public class IAPProduct {

    @TableId(value = "`id`", type = IdType.INPUT)
    private String id;
    private String productType;
    private Long tier;
    private String name;
    private String description;
    private String icon;
    private Long soundId;
    private String currencyType;
    private Long currencyCount;
    private String currencyType2;
    private Long currencyCount2;
    private String unlocks;
    private String platforms;
    private Boolean giftable;
    private LocalDateTime createdAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public Long getTier() {
        return tier;
    }

    public void setTier(Long tier) {
        this.tier = tier;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Long getSoundId() {
        return soundId;
    }

    public void setSoundId(Long soundId) {
        this.soundId = soundId;
    }

    public String getCurrencyType() {
        return currencyType;
    }

    public void setCurrencyType(String currencyType) {
        this.currencyType = currencyType;
    }

    public Long getCurrencyCount() {
        return currencyCount;
    }

    public void setCurrencyCount(Long currencyCount) {
        this.currencyCount = currencyCount;
    }

    public String getCurrencyType2() {
        return currencyType2;
    }

    public void setCurrencyType2(String currencyType2) {
        this.currencyType2 = currencyType2;
    }

    public Long getCurrencyCount2() {
        return currencyCount2;
    }

    public void setCurrencyCount2(Long currencyCount2) {
        this.currencyCount2 = currencyCount2;
    }

    public String getUnlocks() {
        return unlocks;
    }

    public void setUnlocks(String unlocks) {
        this.unlocks = unlocks;
    }

    public String getPlatforms() {
        return platforms;
    }

    public void setPlatforms(String platforms) {
        this.platforms = platforms;
    }

    public Boolean getGiftable() {
        return giftable;
    }

    public void setGiftable(Boolean giftable) {
        this.giftable = giftable;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
