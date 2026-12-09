package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface StatusService {

    /**
     * {@code POST /service/status/api/v1/add_unlock}
     */
    ResponseEntity<JsonNode> addUnlock(ApiRequest request);

    /**
     * {@code POST /service/status/api/v1/delete_unlock}
     */
    ResponseEntity<JsonNode> deleteUnlock(ApiRequest request);

    /**
     * {@code POST /service/status/api/v1/get_unlocks}
     */
    ResponseEntity<JsonNode> getUnlocksStatus(ApiRequest request);
}
