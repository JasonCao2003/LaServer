package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface StatusOperations {

    /**
     * {@code POST /service/status/api/v1/add_unlock}
     */
    ResponseEntity<JsonNode> addUnlock(LegacyApiRequest request);

    /**
     * {@code POST /service/status/api/v1/delete_unlock}
     */
    ResponseEntity<JsonNode> deleteUnlock(LegacyApiRequest request);

    /**
     * {@code POST /service/status/api/v1/get_unlocks}
     */
    ResponseEntity<JsonNode> getUnlocksStatus(LegacyApiRequest request);
}
