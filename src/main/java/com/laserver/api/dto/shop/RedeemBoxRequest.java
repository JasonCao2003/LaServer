package com.laserver.api.dto.shop;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RedeemBoxRequest extends UserSessionRequest {

    private String boxId;
    private String lootboxId;

    public String resolveBoxId() {
        return StrUtil.isNotBlank(boxId) ? boxId : lootboxId;
    }
}
