package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountRoomService {

    /**
     * {@code POST /account/join_friend_game}
     */
    ResponseEntity<JsonNode> joinFriendGame(ApiRequest request);

    /**
     * {@code POST /account/find_previous_or_empty}
     */
    ResponseEntity<JsonNode> findPreviousOrEmpty(ApiRequest request);

    /**
     * {@code POST /account/set_joinable}
     */
    ResponseEntity<JsonNode> setJoinable(ApiRequest request);
}
