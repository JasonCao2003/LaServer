package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface StarwatchAuthController {

    @PostMapping("/starwatch/auth/api/v1/auth")
    ResponseEntity<JsonNode> authenticate(HttpServletRequest request);
}
