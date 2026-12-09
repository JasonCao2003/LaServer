package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("`social_feed_like`")
public class SocialFeedLike {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String socialFeedId;
    private Long createdAt;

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

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }
}
