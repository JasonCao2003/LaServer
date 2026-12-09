package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface AccountProfileController {

    @PostMapping("/account/get_rank")
    ResponseEntity<JsonNode> getRank(HttpServletRequest request);

    @PostMapping("/account/userdata")
    ResponseEntity<JsonNode> getUserData(HttpServletRequest request);

    @PostMapping("/account/sync_user_data")
    ResponseEntity<JsonNode> syncUserData(HttpServletRequest request);

    @PostMapping("/account/get_app_badge_number")
    ResponseEntity<JsonNode> getAppBadgeNumber(HttpServletRequest request);

    @PostMapping("/account/set_device_token")
    ResponseEntity<JsonNode> setDeviceToken(HttpServletRequest request);
}
