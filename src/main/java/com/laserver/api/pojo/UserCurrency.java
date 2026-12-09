package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("`user_currency`")
public class UserCurrency {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private Long candles;
    private Long heart;
    private Long heartWax;
    private Long prestige;
    private Long prestigeVip;
    private Long prestigeWax;
    private Long seasonCandle;
    private Long seasonWax;
    private Long seasonWax14;
    private Long seasonHeart;
    private Long seasonPassToken;
    private Long vip;
    private Long wax;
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

    public Long getCandles() {
        return candles;
    }

    public void setCandles(Long candles) {
        this.candles = candles;
    }

    public Long getHeart() {
        return heart;
    }

    public void setHeart(Long heart) {
        this.heart = heart;
    }

    public Long getHeartWax() {
        return heartWax;
    }

    public void setHeartWax(Long heartWax) {
        this.heartWax = heartWax;
    }

    public Long getPrestige() {
        return prestige;
    }

    public void setPrestige(Long prestige) {
        this.prestige = prestige;
    }

    public Long getPrestigeVip() {
        return prestigeVip;
    }

    public void setPrestigeVip(Long prestigeVip) {
        this.prestigeVip = prestigeVip;
    }

    public Long getPrestigeWax() {
        return prestigeWax;
    }

    public void setPrestigeWax(Long prestigeWax) {
        this.prestigeWax = prestigeWax;
    }

    public Long getSeasonCandle() {
        return seasonCandle;
    }

    public void setSeasonCandle(Long seasonCandle) {
        this.seasonCandle = seasonCandle;
    }

    public Long getSeasonWax() {
        return seasonWax;
    }

    public void setSeasonWax(Long seasonWax) {
        this.seasonWax = seasonWax;
    }

    public Long getSeasonWax14() {
        return seasonWax14;
    }

    public void setSeasonWax14(Long seasonWax14) {
        this.seasonWax14 = seasonWax14;
    }

    public Long getSeasonHeart() {
        return seasonHeart;
    }

    public void setSeasonHeart(Long seasonHeart) {
        this.seasonHeart = seasonHeart;
    }

    public Long getSeasonPassToken() {
        return seasonPassToken;
    }

    public void setSeasonPassToken(Long seasonPassToken) {
        this.seasonPassToken = seasonPassToken;
    }

    public Long getVip() {
        return vip;
    }

    public void setVip(Long vip) {
        this.vip = vip;
    }

    public Long getWax() {
        return wax;
    }

    public void setWax(Long wax) {
        this.wax = wax;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
