package com.laserver.api.dto.recording;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecordingGetRequest extends UserSessionRequest {

    private String recordingId;
    private String resourceId;
    private String id;
    private Object recording;
    private String levelId;

    public String resolveRecordingId() {
        for (String s : new String[]{recordingId, resourceId, id}) {
            if (StrUtil.isNotBlank(s)) {
                return s.trim();
            }
        }
        if (recording instanceof String s && StrUtil.isNotBlank(s)) {
            return s.trim();
        }
        if (recording instanceof Map<?, ?> m) {
            Object inner = m.get("recording_id") != null ? m.get("recording_id") : m.get("id");
            if (inner != null && StrUtil.isNotBlank(String.valueOf(inner))) {
                return String.valueOf(inner).trim();
            }
        }
        return "";
    }
}
