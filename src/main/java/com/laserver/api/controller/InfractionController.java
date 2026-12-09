package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface InfractionController {

    @PostMapping("/service/infraction/api/v1/get_infractions_status_decorated")
    ResponseEntity<JsonNode> getInfractionsStatusDecorated(HttpServletRequest request);
}
