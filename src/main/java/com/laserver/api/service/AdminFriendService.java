package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AdminFriendService {

    /**
     * {@code POST/GET /admin/api/friends_list}
     */
    ResponseEntity<JsonNode> listFriends(ApiRequest request);

    /**
     * {@code POST/GET /admin/api/friends_set}
     */
    ResponseEntity<JsonNode> setFriends(ApiRequest request);

    /**
     * {@code POST/GET /admin/api/friends_clear}
     */
    ResponseEntity<JsonNode> clearFriends(ApiRequest request);
}
