package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface TrustController {

    @PostMapping("/service/trust/api/v1/get_capped")
    ResponseEntity<JsonNode> getCapped(HttpServletRequest request);

    @PostMapping("/service/trust/api/v1/get")
    ResponseEntity<JsonNode> getTrust(HttpServletRequest request);
}
