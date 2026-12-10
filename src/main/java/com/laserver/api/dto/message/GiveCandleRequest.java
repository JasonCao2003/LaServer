package com.laserver.api.dto.message;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class GiveCandleRequest extends UserSessionRequest {

    private String recvUser;
    private String receiver;
    private String to;
    private Integer abilityId;
    private Integer abilityCost;
    private List<Object> pos;
    private Object levelId;

    public String resolveTarget() {
        if (StrUtil.isNotBlank(recvUser)) {
            return recvUser;
        }
        if (StrUtil.isNotBlank(receiver)) {
            return receiver;
        }
        return to;
    }
}
