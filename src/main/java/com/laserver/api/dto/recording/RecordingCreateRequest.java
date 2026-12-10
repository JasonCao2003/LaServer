package com.laserver.api.dto.recording;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecordingCreateRequest extends UserSessionRequest {

    private String recordingId;
    private String levelId;
    private String poolType;
    private String name;
    private String title;
    private String message;
    private Object recordingData;

    public String resolveAuthor() {
        String uid = StrUtil.nullToEmpty(getUser());
        String claimed = StrUtil.nullToEmpty(getUserId());
        if (StrUtil.isNotBlank(uid) && claimed.matches("[0-]*")) {
            return uid;
        }
        return StrUtil.isNotBlank(uid) ? uid : claimed;
    }

    public String resolveName() {
        for (String s : new String[]{name, title, message}) {
            if (StrUtil.isNotBlank(s)) {
                return s;
            }
        }
        return "";
    }
}
