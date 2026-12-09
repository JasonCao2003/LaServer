package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface SocialFeedController {

    @PostMapping("/service/social-feed/api/v2/get_curated_feeds")
    ResponseEntity<JsonNode> getCuratedFeed(HttpServletRequest request);

    @PostMapping("/service/social-feed/api/v1/get_user_feeds")
    ResponseEntity<JsonNode> getUserFeedsV1(HttpServletRequest request);

    @PostMapping("/service/social-feed/api/v1/get_by_ids")
    ResponseEntity<JsonNode> getByIdsV1(HttpServletRequest request);

    @PostMapping("/service/social-feed/api/v1/create")
    ResponseEntity<JsonNode> socialFeedCreate(HttpServletRequest request);

    @PostMapping("/service/social-feed/api/v1/hide")
    ResponseEntity<JsonNode> socialFeedHide(HttpServletRequest request);

    @PostMapping("/service/social-feed/api/v1/like")
    ResponseEntity<JsonNode> like(HttpServletRequest request);

    @PostMapping("/service/social-feed/api/v1/super_like")
    ResponseEntity<JsonNode> socialFeedSuperLike(HttpServletRequest request);

    @PostMapping("/service/social-feed/api/v1/delete")
    ResponseEntity<JsonNode> socialFeedDelete(HttpServletRequest request);

    @PostMapping("/service/social-feed/api/v1/edit")
    ResponseEntity<JsonNode> socialFeedEdit(HttpServletRequest request);

    @PostMapping("/service/social-feed/api/v1/get_reactions")
    ResponseEntity<JsonNode> socialFeedGetReactions(HttpServletRequest request);

    @PostMapping("/service/social-feed/api/v2/comments")
    ResponseEntity<JsonNode> socialFeedComments(HttpServletRequest request);

    @PostMapping("/service/social-feed/api/v1/report")
    ResponseEntity<JsonNode> socialFeedReport(HttpServletRequest request);

    @PostMapping("/service/social-feed/api/v2/get_penpals")
    ResponseEntity<JsonNode> socialFeedGetPenpals(HttpServletRequest request);

    @PostMapping("/service/social-feed/api/v2/get_penpal_by_id")
    ResponseEntity<JsonNode> socialFeedGetPenpalById(HttpServletRequest request);
}
