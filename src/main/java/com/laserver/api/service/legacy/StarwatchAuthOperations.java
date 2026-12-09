package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface StarwatchAuthOperations {

    /**
     * {@code POST /starwatch/auth/api/v1/auth}
     */
    ResponseEntity<JsonNode> authenticate(LegacyApiRequest request);
}
