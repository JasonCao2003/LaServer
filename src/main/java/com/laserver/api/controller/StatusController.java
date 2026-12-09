package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface StatusController {

    @PostMapping("/service/status/api/v1/add_unlock")
    ResponseEntity<JsonNode> addUnlock(HttpServletRequest request);

    @PostMapping("/service/status/api/v1/delete_unlock")
    ResponseEntity<JsonNode> deleteUnlock(HttpServletRequest request);

    @PostMapping("/service/status/api/v1/get_unlocks")
    ResponseEntity<JsonNode> getUnlocksStatus(HttpServletRequest request);
}
