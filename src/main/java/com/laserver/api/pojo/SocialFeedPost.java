package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("`social_feed_post`")
public class SocialFeedPost {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String socialFeedId;
    private String poolType;
    private String poolName;
    private String message;
    private Long createdAt;
    private Long expireAt;
    private Long likesCount;
    private Long commentsCount;
    private Long reportCount;
    private Long hideCount;
    private Long attemptCount;
    private Long succeedCount;
    private Boolean isPoisoned;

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

    public String getSocialFeedId() {
        return socialFeedId;
    }

    public void setSocialFeedId(String socialFeedId) {
        this.socialFeedId = socialFeedId;
    }

    public String getPoolType() {
        return poolType;
    }

    public void setPoolType(String poolType) {
        this.poolType = poolType;
    }

    public String getPoolName() {
        return poolName;
    }

    public void setPoolName(String poolName) {
        this.poolName = poolName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    public Long getExpireAt() {
        return expireAt;
    }

    public void setExpireAt(Long expireAt) {
        this.expireAt = expireAt;
    }

    public Long getLikesCount() {
        return likesCount;
    }

    public void setLikesCount(Long likesCount) {
        this.likesCount = likesCount;
    }

    public Long getCommentsCount() {
        return commentsCount;
    }

    public void setCommentsCount(Long commentsCount) {
        this.commentsCount = commentsCount;
    }

    public Long getReportCount() {
        return reportCount;
    }

    public void setReportCount(Long reportCount) {
        this.reportCount = reportCount;
    }

    public Long getHideCount() {
        return hideCount;
    }

    public void setHideCount(Long hideCount) {
        this.hideCount = hideCount;
    }

    public Long getAttemptCount() {
        return attemptCount;
    }

    public void setAttemptCount(Long attemptCount) {
        this.attemptCount = attemptCount;
    }

    public Long getSucceedCount() {
        return succeedCount;
    }

    public void setSucceedCount(Long succeedCount) {
        this.succeedCount = succeedCount;
    }

    public Boolean getIsPoisoned() {
        return isPoisoned;
    }

    public void setIsPoisoned(Boolean isPoisoned) {
        this.isPoisoned = isPoisoned;
    }
}
