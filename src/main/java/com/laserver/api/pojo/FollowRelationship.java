package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`follow_relationship`")
public class FollowRelationship {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String followerId;
    private String followingId;
    private String status;
    private LocalDateTime createdAt;
}
