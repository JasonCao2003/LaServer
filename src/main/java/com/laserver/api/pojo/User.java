package com.laserver.api.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("`user`")
public class User {

    @TableId(value = "`id`", type = IdType.INPUT)
    private String id;
    private String device;
    private String deviceIdentifier;
    private String session;
    private String recoveryToken;
    private Long version;
    private String platform;
    private Long isBanned;
    private Long banDuration;
    private Long banStartTime;
    private Long banEndTime;
    private Long isAuthorized;
    private String ipAddress;
    private Long createdAt;
    private String remark;
    private String deviceName;
    private String deviceType;
    private String deviceModel;
    private String deviceOs;
    private String userAgent;
}
