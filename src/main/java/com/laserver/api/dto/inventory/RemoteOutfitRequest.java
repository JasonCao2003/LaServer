package com.laserver.api.dto.inventory;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RemoteOutfitRequest extends UserSessionRequest {

    private String target;
    private String targetUser;
    private String remoteUser;

    public String resolveTarget() {
        if (StrUtil.isNotBlank(target)) return target;
        if (StrUtil.isNotBlank(targetUser)) return targetUser;
        return remoteUser;
    }
}
