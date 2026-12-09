package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountRoomOperations {

    /**
     * {@code POST /account/join_friend_game}
     */
    ResponseEntity<JsonNode> joinFriendGame(LegacyApiRequest request);

    /**
     * {@code POST /account/find_previous_or_empty}
     */
    ResponseEntity<JsonNode> findPreviousOrEmpty(LegacyApiRequest request);

    /**
     * {@code POST /account/set_joinable}
     */
    ResponseEntity<JsonNode> setJoinable(LegacyApiRequest request);
}
