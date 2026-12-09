package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface StarwatchAuthService {

    /**
     * {@code POST /starwatch/auth/api/v1/auth}
     */
    ResponseEntity<JsonNode> authenticate(ApiRequest request);
}
