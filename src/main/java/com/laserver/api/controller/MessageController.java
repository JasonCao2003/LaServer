package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface MessageController {

    @PostMapping("/service/message/api/v2/get_all")
    ResponseEntity<JsonNode> getAllMessagesV2(HttpServletRequest request);

    @PostMapping("/service/message/api/v1/get_all")
    ResponseEntity<JsonNode> getAllMessagesV1(HttpServletRequest request);

    @PostMapping("/service/message/api/v1/get")
    ResponseEntity<JsonNode> getMessage(HttpServletRequest request);

    @PostMapping("/service/message/api/v1/mark_received")
    ResponseEntity<JsonNode> markReceived(HttpServletRequest request);

    @PostMapping("/service/message/api/v1/mark_seen")
    ResponseEntity<JsonNode> markSeen(HttpServletRequest request);
}
