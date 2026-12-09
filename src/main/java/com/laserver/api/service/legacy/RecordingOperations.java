package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface RecordingOperations {

    /**
     * {@code POST /service/recording/api/v1/create}
     */
    ResponseEntity<JsonNode> recordingCreate(LegacyApiRequest request);

    /**
     * {@code POST /service/recording/api/v1/get}
     */
    ResponseEntity<JsonNode> recordingGet(LegacyApiRequest request);

    /**
     * {@code POST /service/recording/api/v2/create}
     */
    ResponseEntity<JsonNode> recordingV2Create(LegacyApiRequest request);

    /**
     * {@code POST /service/recording/api/v2/update}
     */
    ResponseEntity<JsonNode> recordingV2Update(LegacyApiRequest request);

    /**
     * {@code POST /service/recording/api/v2/get}
     */
    ResponseEntity<JsonNode> recordingV2Get(LegacyApiRequest request);

    /**
     * {@code GET /ugc/<path:subpath>}
     */
    ResponseEntity<byte[]> serveRecordingUgc(String subpath, LegacyApiRequest request);
}
