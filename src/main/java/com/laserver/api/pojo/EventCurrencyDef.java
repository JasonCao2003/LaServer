package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("`event_currency_def`")
public class EventCurrencyDef {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String currencyId;
    private String eventName;
    private String nameStringKey;
    private String hudIcon;
    private String clientCurrency;
    private Long forgeCost;
    private String forgeRateResetEvent;
    private Boolean purchasable;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCurrencyId() {
        return currencyId;
    }

    public void setCurrencyId(String currencyId) {
        this.currencyId = currencyId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getNameStringKey() {
        return nameStringKey;
    }

    public void setNameStringKey(String nameStringKey) {
        this.nameStringKey = nameStringKey;
    }

    public String getHudIcon() {
        return hudIcon;
    }

    public void setHudIcon(String hudIcon) {
        this.hudIcon = hudIcon;
    }

    public String getClientCurrency() {
        return clientCurrency;
    }

    public void setClientCurrency(String clientCurrency) {
        this.clientCurrency = clientCurrency;
    }

    public Long getForgeCost() {
        return forgeCost;
    }

    public void setForgeCost(Long forgeCost) {
        this.forgeCost = forgeCost;
    }

    public String getForgeRateResetEvent() {
        return forgeRateResetEvent;
    }

    public void setForgeRateResetEvent(String forgeRateResetEvent) {
        this.forgeRateResetEvent = forgeRateResetEvent;
    }

    public Boolean getPurchasable() {
        return purchasable;
    }

    public void setPurchasable(Boolean purchasable) {
        this.purchasable = purchasable;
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
