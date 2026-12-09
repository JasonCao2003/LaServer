package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

public interface RecordingController {

    @PostMapping("/service/recording/api/v1/create")
    ResponseEntity<JsonNode> recordingCreate(HttpServletRequest request);

    @PostMapping("/service/recording/api/v1/get")
    ResponseEntity<JsonNode> recordingGet(HttpServletRequest request);

    @PostMapping("/service/recording/api/v2/create")
    ResponseEntity<JsonNode> recordingV2Create(HttpServletRequest request);

    @PostMapping("/service/recording/api/v2/update")
    ResponseEntity<JsonNode> recordingV2Update(HttpServletRequest request);

    @PostMapping("/service/recording/api/v2/get")
    ResponseEntity<JsonNode> recordingV2Get(HttpServletRequest request);

    @GetMapping("/ugc/{*subpath}")
    ResponseEntity<byte[]> serveRecordingUgc(@PathVariable("subpath") String subpath, HttpServletRequest request);
}
