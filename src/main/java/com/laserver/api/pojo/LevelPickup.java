package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("`level_pickup`")
public class LevelPickup {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private Long level;
    private String emitterName;
    private String eventName;
    private Long preactiveDuration;
    private String poolName;
    private Long poolAmount;
    private Long lastChunkSeq;
    private Long emitInterval;
    private String currencyType;
    private Long collected;
    private Long chunksPerEmit;
    private String chunkSizeLikelihood;
    private String chunkSizeAmount;
    private Long activeDuration;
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

    public Long getLevel() {
        return level;
    }

    public void setLevel(Long level) {
        this.level = level;
    }

    public String getEmitterName() {
        return emitterName;
    }

    public void setEmitterName(String emitterName) {
        this.emitterName = emitterName;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public Long getPreactiveDuration() {
        return preactiveDuration;
    }

    public void setPreactiveDuration(Long preactiveDuration) {
        this.preactiveDuration = preactiveDuration;
    }

    public String getPoolName() {
        return poolName;
    }

    public void setPoolName(String poolName) {
        this.poolName = poolName;
    }

    public Long getPoolAmount() {
        return poolAmount;
    }

    public void setPoolAmount(Long poolAmount) {
        this.poolAmount = poolAmount;
    }

    public Long getLastChunkSeq() {
        return lastChunkSeq;
    }

    public void setLastChunkSeq(Long lastChunkSeq) {
        this.lastChunkSeq = lastChunkSeq;
    }

    public Long getEmitInterval() {
        return emitInterval;
    }

    public void setEmitInterval(Long emitInterval) {
        this.emitInterval = emitInterval;
    }

    public String getCurrencyType() {
        return currencyType;
    }

    public void setCurrencyType(String currencyType) {
        this.currencyType = currencyType;
    }

    public Long getCollected() {
        return collected;
    }

    public void setCollected(Long collected) {
        this.collected = collected;
    }

    public Long getChunksPerEmit() {
        return chunksPerEmit;
    }

    public void setChunksPerEmit(Long chunksPerEmit) {
        this.chunksPerEmit = chunksPerEmit;
    }

    public String getChunkSizeLikelihood() {
        return chunkSizeLikelihood;
    }

    public void setChunkSizeLikelihood(String chunkSizeLikelihood) {
        this.chunkSizeLikelihood = chunkSizeLikelihood;
    }

    public String getChunkSizeAmount() {
        return chunkSizeAmount;
    }

    public void setChunkSizeAmount(String chunkSizeAmount) {
        this.chunkSizeAmount = chunkSizeAmount;
    }

    public Long getActiveDuration() {
        return activeDuration;
    }

    public void setActiveDuration(Long activeDuration) {
        this.activeDuration = activeDuration;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
