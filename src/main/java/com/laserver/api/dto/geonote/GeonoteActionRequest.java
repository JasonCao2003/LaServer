package com.laserver.api.dto.geonote;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeonoteActionRequest extends UserSessionRequest {

    private String geonoteId;
    private String id;
    private String message;
    private String msg;
    private Object levelId;
    private Boolean liked;
    private Boolean visible;
    private Boolean reported;
    private Integer emojiId;

    public String resolveGeonoteId() {
        return StrUtil.isNotBlank(geonoteId) ? geonoteId : StrUtil.nullToEmpty(id);
    }

    public String resolveMessage() {
        return StrUtil.isNotBlank(message) ? message : StrUtil.nullToEmpty(msg);
    }
}
