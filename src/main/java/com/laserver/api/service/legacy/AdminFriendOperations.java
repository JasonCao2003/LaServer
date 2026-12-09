package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AdminFriendOperations {

    /**
     * {@code POST/GET /admin/api/friends_list}
     */
    ResponseEntity<JsonNode> listFriends(LegacyApiRequest request);

    /**
     * {@code POST/GET /admin/api/friends_set}
     */
    ResponseEntity<JsonNode> setFriends(LegacyApiRequest request);

    /**
     * {@code POST/GET /admin/api/friends_clear}
     */
    ResponseEntity<JsonNode> clearFriends(LegacyApiRequest request);
}
