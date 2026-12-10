package com.laserver.api.dto.relationship;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SendFreeGiftRequest extends UserSessionRequest {

    private String target;
    private String recvUser;
    private String to;
    private String giftType;

    public String resolveTarget() {
        if (StrUtil.isNotBlank(target)) return target;
        if (StrUtil.isNotBlank(recvUser)) return recvUser;
        return to;
    }
}
