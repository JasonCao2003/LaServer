package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface TrustOperations {

    /**
     * {@code POST /service/trust/api/v1/get_capped}
     */
    ResponseEntity<JsonNode> getCapped(LegacyApiRequest request);

    /**
     * {@code POST /service/trust/api/v1/get}
     */
    ResponseEntity<JsonNode> getTrust(LegacyApiRequest request);
}
