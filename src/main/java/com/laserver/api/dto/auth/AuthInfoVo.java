package com.laserver.api.dto.auth;

import lombok.Data;

/**
 * 登录与创建响应中的 authinfo 对象。
 */
@Data
public class AuthInfoVo {

    private String user;
    private String device;
    private String key;
    private String recoveryToken;
}
