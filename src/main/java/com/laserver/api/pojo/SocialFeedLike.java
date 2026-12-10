package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`social_feed_like`")
public class SocialFeedLike {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String socialFeedId;
    private Long createdAt;
}
