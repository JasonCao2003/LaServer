package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AuthService {

    /**
     * {@code POST /service/auth/api/v1/token}
     */
    ResponseEntity<JsonNode> getAuthToken(ApiRequest request);
}
