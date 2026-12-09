package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface AuthController {

    @PostMapping("/service/auth/api/v1/token")
    ResponseEntity<JsonNode> getAuthToken(HttpServletRequest request);
}
