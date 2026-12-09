package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface SocialFeedService {

    /**
     * {@code POST /service/social-feed/api/v2/get_curated_feeds}
     */
    ResponseEntity<JsonNode> getCuratedFeed(ApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/get_user_feeds}
     */
    ResponseEntity<JsonNode> getUserFeedsV1(ApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/get_by_ids}
     */
    ResponseEntity<JsonNode> getByIdsV1(ApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/create}
     */
    ResponseEntity<JsonNode> socialFeedCreate(ApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/hide}
     */
    ResponseEntity<JsonNode> socialFeedHide(ApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/like}
     */
    ResponseEntity<JsonNode> like(ApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/super_like}
     */
    ResponseEntity<JsonNode> socialFeedSuperLike(ApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/delete}
     */
    ResponseEntity<JsonNode> socialFeedDelete(ApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/edit}
     */
    ResponseEntity<JsonNode> socialFeedEdit(ApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/get_reactions}
     */
    ResponseEntity<JsonNode> socialFeedGetReactions(ApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v2/comments}
     */
    ResponseEntity<JsonNode> socialFeedComments(ApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/report}
     */
    ResponseEntity<JsonNode> socialFeedReport(ApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v2/get_penpals}
     */
    ResponseEntity<JsonNode> socialFeedGetPenpals(ApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v2/get_penpal_by_id}
     */
    ResponseEntity<JsonNode> socialFeedGetPenpalById(ApiRequest request);
}
