package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface StageController {

    @PostMapping("/service/stage/api/v1/get")
    ResponseEntity<JsonNode> getStage(HttpServletRequest request);

    @PostMapping("/service/stage/api/v1/set")
    ResponseEntity<JsonNode> setStage(HttpServletRequest request);

    @PostMapping("/service/stage/api/v1/friends_in_apartments")
    ResponseEntity<JsonNode> friendsInApartments(HttpServletRequest request);

    @PostMapping("/service/stage/api/v1/leave_apartment")
    ResponseEntity<JsonNode> leaveApartment(HttpServletRequest request);

    @PostMapping("/service/stage/api/v1/update_apartment_status")
    ResponseEntity<JsonNode> updateApartmentStatus(HttpServletRequest request);
}
