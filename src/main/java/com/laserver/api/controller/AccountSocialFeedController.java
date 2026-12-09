package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface AccountSocialFeedController {

    @PostMapping("/account/social_feed/create")
    ResponseEntity<JsonNode> createSocialFeed(HttpServletRequest request);

    @PostMapping("/account/social_feed/get_user_feeds")
    ResponseEntity<JsonNode> getUserFeeds(HttpServletRequest request);

    @PostMapping("/account/social_feed/get_curated_feeds")
    ResponseEntity<JsonNode> getCuratedFeeds(HttpServletRequest request);

    @PostMapping("/account/social_feed/get_reactions")
    ResponseEntity<JsonNode> getSocialFeedReactions(HttpServletRequest request);

    @PostMapping("/account/social_feed/like")
    ResponseEntity<JsonNode> socialFeedLike(HttpServletRequest request);

    @PostMapping("/account/social_feed/delete")
    ResponseEntity<JsonNode> deleteSocialFeed(HttpServletRequest request);
}
