package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`external_account_friend`")
public class ExternalAccountFriend {

    @TableId(value = "`id`", type = IdType.AUTO)
    private Long id;
    private String userId;
    private String externalAccountId;
    private String externalPlatform;
    private String friendUserId;
    private String friendNickname;
    private String friendAvatar;
    private Boolean isConnected;
    private Long connectedAt;
    private LocalDateTime createdAt;
}
