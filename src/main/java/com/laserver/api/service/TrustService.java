package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface TrustService {

    /**
     * {@code POST /service/trust/api/v1/get_capped}
     */
    ResponseEntity<JsonNode> getCapped(ApiRequest request);

    /**
     * {@code POST /service/trust/api/v1/get}
     */
    ResponseEntity<JsonNode> getTrust(ApiRequest request);
}
