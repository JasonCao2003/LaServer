package com.laserver.api.dto.recording;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecordingUpdateRequest extends UserSessionRequest {

    private String recordingId;
    private Integer chunk;
    private Object recordingData;
}
