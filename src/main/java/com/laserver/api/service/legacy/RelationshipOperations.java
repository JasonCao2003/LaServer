package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface RelationshipOperations {

    /**
     * {@code POST /service/relationship/api/v1/get_all_friend_gist}
     */
    ResponseEntity<JsonNode> getAllFriendGist(LegacyApiRequest request);

    /**
     * {@code POST /service/relationship/api/v1/get_follower_count}
     */
    ResponseEntity<JsonNode> getFollowerCount(LegacyApiRequest request);

    /**
     * {@code POST/OPTIONS /service/relationship/api/v1/update_friend_constellation_pages}
     */
    ResponseEntity<JsonNode> updateFriendConstellationPages(LegacyApiRequest request);

    /**
     * {@code POST /service/relationship/api/v1/free_gifts/get_pending}
     */
    ResponseEntity<JsonNode> getPendingFreeGifts(LegacyApiRequest request);

    /**
     * {@code POST/OPTIONS /service/relationship/api/v1/free_gifts/send}
     */
    ResponseEntity<JsonNode> sendFreeGift(LegacyApiRequest request);

    /**
     * {@code POST /service/relationship/api/v1/free_gifts/claim}
     */
    ResponseEntity<JsonNode> claimFreeGift(LegacyApiRequest request);

    /**
     * {@code POST /service/relationship/api/v1/add_follow}
     */
    ResponseEntity<JsonNode> relationshipAddFollow(LegacyApiRequest request);

    /**
     * {@code POST /service/relationship/api/v1/set_follow_name}
     */
    ResponseEntity<JsonNode> relationshipSetFollowName(LegacyApiRequest request);

    /**
     * {@code POST /service/relationship/api/v1/delete_follow}
     */
    ResponseEntity<JsonNode> relationshipDeleteFollow(LegacyApiRequest request);
}
