package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountAuthOperations {

    /**
     * {@code POST /account/auth/create}
     */
    ResponseEntity<JsonNode> authCreate(LegacyApiRequest request);

    /**
     * {@code POST /account/create}
     */
    ResponseEntity<JsonNode> createAccount(LegacyApiRequest request);

    /**
     * {@code POST /account/auth/login}
     */
    ResponseEntity<JsonNode> authLogin(LegacyApiRequest request);

    /**
     * {@code POST /account/login}
     */
    ResponseEntity<JsonNode> login(LegacyApiRequest request);
}
