package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountSocialFeedOperations {

    /**
     * {@code POST /account/social_feed/create}
     */
    ResponseEntity<JsonNode> createSocialFeed(LegacyApiRequest request);

    /**
     * {@code POST /account/social_feed/get_user_feeds}
     */
    ResponseEntity<JsonNode> getUserFeeds(LegacyApiRequest request);

    /**
     * {@code POST /account/social_feed/get_curated_feeds}
     */
    ResponseEntity<JsonNode> getCuratedFeeds(LegacyApiRequest request);

    /**
     * {@code POST /account/social_feed/get_reactions}
     */
    ResponseEntity<JsonNode> getSocialFeedReactions(LegacyApiRequest request);

    /**
     * {@code POST /account/social_feed/like}
     */
    ResponseEntity<JsonNode> socialFeedLike(LegacyApiRequest request);

    /**
     * {@code POST /account/social_feed/delete}
     */
    ResponseEntity<JsonNode> deleteSocialFeed(LegacyApiRequest request);
}
