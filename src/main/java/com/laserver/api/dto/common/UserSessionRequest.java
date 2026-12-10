package com.laserver.api.dto.common;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * 通用用户会话请求体（兼容 user / user_id 字段）。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserSessionRequest {

    private String user;
    private String userId;
    private String session;

    public String resolveUserId() {
        return StrUtil.isNotBlank(user) ? user : userId;
    }
}
