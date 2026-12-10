package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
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
}
