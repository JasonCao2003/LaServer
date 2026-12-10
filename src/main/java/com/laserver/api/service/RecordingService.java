package com.laserver.api.service;

import com.laserver.api.dto.recording.RecordingCreateRequest;
import com.laserver.api.dto.recording.RecordingGetRequest;
import com.laserver.api.dto.recording.RecordingUpdateRequest;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface RecordingService {

    /**
     * {@code POST /service/recording/api/v1/create}
     */
    Map<String, Object> recordingCreate(RecordingCreateRequest req);

    /**
     * {@code POST /service/recording/api/v1/get}
     */
    Map<String, Object> recordingGet(RecordingGetRequest req);

    /**
     * {@code POST /service/recording/api/v2/create}
     */
    Map<String, Object> recordingV2Create(RecordingCreateRequest req, String publicBase);

    /**
     * {@code POST /service/recording/api/v2/update}
     */
    Map<String, Object> recordingV2Update(RecordingUpdateRequest req, String publicBase);

    /**
     * {@code POST /service/recording/api/v2/get}
     */
    Map<String, Object> recordingV2Get(RecordingGetRequest req, String publicBase);

    /**
     * {@code GET /ugc/<path:subpath>}
     */
    ResponseEntity<byte[]> serveRecordingUgc(String subpath, String rangeHeader);
}
