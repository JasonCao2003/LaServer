package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountAuthService {

    /**
     * {@code POST /account/auth/create}
     */
    ResponseEntity<JsonNode> authCreate(ApiRequest request);

    /**
     * {@code POST /account/create}
     */
    ResponseEntity<JsonNode> createAccount(ApiRequest request);

    /**
     * {@code POST /account/auth/login}
     */
    ResponseEntity<JsonNode> authLogin(ApiRequest request);

    /**
     * {@code POST /account/login}
     */
    ResponseEntity<JsonNode> login(ApiRequest request);
}
