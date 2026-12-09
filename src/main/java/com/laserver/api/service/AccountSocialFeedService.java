package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountSocialFeedService {

    /**
     * {@code POST /account/social_feed/create}
     */
    ResponseEntity<JsonNode> createSocialFeed(ApiRequest request);

    /**
     * {@code POST /account/social_feed/get_user_feeds}
     */
    ResponseEntity<JsonNode> getUserFeeds(ApiRequest request);

    /**
     * {@code POST /account/social_feed/get_curated_feeds}
     */
    ResponseEntity<JsonNode> getCuratedFeeds(ApiRequest request);

    /**
     * {@code POST /account/social_feed/get_reactions}
     */
    ResponseEntity<JsonNode> getSocialFeedReactions(ApiRequest request);

    /**
     * {@code POST /account/social_feed/like}
     */
    ResponseEntity<JsonNode> socialFeedLike(ApiRequest request);

    /**
     * {@code POST /account/social_feed/delete}
     */
    ResponseEntity<JsonNode> deleteSocialFeed(ApiRequest request);
}
