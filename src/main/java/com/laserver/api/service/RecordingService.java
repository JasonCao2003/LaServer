package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface RecordingService {

    /**
     * {@code POST /service/recording/api/v1/create}
     */
    ResponseEntity<JsonNode> recordingCreate(ApiRequest request);

    /**
     * {@code POST /service/recording/api/v1/get}
     */
    ResponseEntity<JsonNode> recordingGet(ApiRequest request);

    /**
     * {@code POST /service/recording/api/v2/create}
     */
    ResponseEntity<JsonNode> recordingV2Create(ApiRequest request);

    /**
     * {@code POST /service/recording/api/v2/update}
     */
    ResponseEntity<JsonNode> recordingV2Update(ApiRequest request);

    /**
     * {@code POST /service/recording/api/v2/get}
     */
    ResponseEntity<JsonNode> recordingV2Get(ApiRequest request);

    /**
     * {@code GET /ugc/<path:subpath>}
     */
    ResponseEntity<byte[]> serveRecordingUgc(String subpath, ApiRequest request);
}
