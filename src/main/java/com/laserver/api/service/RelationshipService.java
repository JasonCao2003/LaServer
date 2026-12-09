package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface RelationshipService {

    /**
     * {@code POST /service/relationship/api/v1/get_all_friend_gist}
     */
    ResponseEntity<JsonNode> getAllFriendGist(ApiRequest request);

    /**
     * {@code POST /service/relationship/api/v1/get_follower_count}
     */
    ResponseEntity<JsonNode> getFollowerCount(ApiRequest request);

    /**
     * {@code POST/OPTIONS /service/relationship/api/v1/update_friend_constellation_pages}
     */
    ResponseEntity<JsonNode> updateFriendConstellationPages(ApiRequest request);

    /**
     * {@code POST /service/relationship/api/v1/free_gifts/get_pending}
     */
    ResponseEntity<JsonNode> getPendingFreeGifts(ApiRequest request);

    /**
     * {@code POST/OPTIONS /service/relationship/api/v1/free_gifts/send}
     */
    ResponseEntity<JsonNode> sendFreeGift(ApiRequest request);

    /**
     * {@code POST /service/relationship/api/v1/free_gifts/claim}
     */
    ResponseEntity<JsonNode> claimFreeGift(ApiRequest request);

    /**
     * {@code POST /service/relationship/api/v1/add_follow}
     */
    ResponseEntity<JsonNode> relationshipAddFollow(ApiRequest request);

    /**
     * {@code POST /service/relationship/api/v1/set_follow_name}
     */
    ResponseEntity<JsonNode> relationshipSetFollowName(ApiRequest request);

    /**
     * {@code POST /service/relationship/api/v1/delete_follow}
     */
    ResponseEntity<JsonNode> relationshipDeleteFollow(ApiRequest request);
}
