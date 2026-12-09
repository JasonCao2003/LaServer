package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("`friend_status`")
public class FriendStatus {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String friendId;
    private Long given;
    private Long recvd;
    private String nickname;
    private Long whenCreated;
    private Long level;
    private String abilities;
    private String hints;
    private String outfit;
    private Long playerBadgeType;
    private Boolean localSoftDeleted;
    private String attitude;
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

    public String getFriendId() {
        return friendId;
    }

    public void setFriendId(String friendId) {
        this.friendId = friendId;
    }

    public Long getGiven() {
        return given;
    }

    public void setGiven(Long given) {
        this.given = given;
    }

    public Long getRecvd() {
        return recvd;
    }

    public void setRecvd(Long recvd) {
        this.recvd = recvd;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Long getWhenCreated() {
        return whenCreated;
    }

    public void setWhenCreated(Long whenCreated) {
        this.whenCreated = whenCreated;
    }

    public Long getLevel() {
        return level;
    }

    public void setLevel(Long level) {
        this.level = level;
    }

    public String getAbilities() {
        return abilities;
    }

    public void setAbilities(String abilities) {
        this.abilities = abilities;
    }

    public String getHints() {
        return hints;
    }

    public void setHints(String hints) {
        this.hints = hints;
    }

    public String getOutfit() {
        return outfit;
    }

    public void setOutfit(String outfit) {
        this.outfit = outfit;
    }

    public Long getPlayerBadgeType() {
        return playerBadgeType;
    }

    public void setPlayerBadgeType(Long playerBadgeType) {
        this.playerBadgeType = playerBadgeType;
    }

    public Boolean getLocalSoftDeleted() {
        return localSoftDeleted;
    }

    public void setLocalSoftDeleted(Boolean localSoftDeleted) {
        this.localSoftDeleted = localSoftDeleted;
    }

    public String getAttitude() {
        return attitude;
    }

    public void setAttitude(String attitude) {
        this.attitude = attitude;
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
