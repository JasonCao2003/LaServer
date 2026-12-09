package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface AccountRoomController {

    @PostMapping("/account/join_friend_game")
    ResponseEntity<JsonNode> joinFriendGame(HttpServletRequest request);

    @PostMapping("/account/find_previous_or_empty")
    ResponseEntity<JsonNode> findPreviousOrEmpty(HttpServletRequest request);

    @PostMapping("/account/set_joinable")
    ResponseEntity<JsonNode> setJoinable(HttpServletRequest request);
}
