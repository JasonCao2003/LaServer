package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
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
}
