package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AuthOperations {

    /**
     * {@code POST /service/auth/api/v1/token}
     */
    ResponseEntity<JsonNode> getAuthToken(LegacyApiRequest request);
}
