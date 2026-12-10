package com.laserver.api.dto.status;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * /service/status/api/v1/delete_unlock 请求体。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StatusUnlockDeleteRequest {

    private String user;
    private String userId;
    private String session;
    private String name;

    public String resolveUserId() {
        return StrUtil.isNotBlank(user) ? user : userId;
    }
}
