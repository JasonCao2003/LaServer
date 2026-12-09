package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface SocialFeedOperations {

    /**
     * {@code POST /service/social-feed/api/v2/get_curated_feeds}
     */
    ResponseEntity<JsonNode> getCuratedFeed(LegacyApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/get_user_feeds}
     */
    ResponseEntity<JsonNode> getUserFeedsV1(LegacyApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/get_by_ids}
     */
    ResponseEntity<JsonNode> getByIdsV1(LegacyApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/create}
     */
    ResponseEntity<JsonNode> socialFeedCreate(LegacyApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/hide}
     */
    ResponseEntity<JsonNode> socialFeedHide(LegacyApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/like}
     */
    ResponseEntity<JsonNode> like(LegacyApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/super_like}
     */
    ResponseEntity<JsonNode> socialFeedSuperLike(LegacyApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/delete}
     */
    ResponseEntity<JsonNode> socialFeedDelete(LegacyApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/edit}
     */
    ResponseEntity<JsonNode> socialFeedEdit(LegacyApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/get_reactions}
     */
    ResponseEntity<JsonNode> socialFeedGetReactions(LegacyApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v2/comments}
     */
    ResponseEntity<JsonNode> socialFeedComments(LegacyApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v1/report}
     */
    ResponseEntity<JsonNode> socialFeedReport(LegacyApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v2/get_penpals}
     */
    ResponseEntity<JsonNode> socialFeedGetPenpals(LegacyApiRequest request);

    /**
     * {@code POST /service/social-feed/api/v2/get_penpal_by_id}
     */
    ResponseEntity<JsonNode> socialFeedGetPenpalById(LegacyApiRequest request);
}
