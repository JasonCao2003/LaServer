package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

public interface RelationshipController {

    @PostMapping("/service/relationship/api/v1/get_all_friend_gist")
    ResponseEntity<JsonNode> getAllFriendGist(HttpServletRequest request);

    @PostMapping("/service/relationship/api/v1/get_follower_count")
    ResponseEntity<JsonNode> getFollowerCount(HttpServletRequest request);

    @RequestMapping(path = "/service/relationship/api/v1/update_friend_constellation_pages", method = {RequestMethod.POST, RequestMethod.OPTIONS})
    ResponseEntity<JsonNode> updateFriendConstellationPages(HttpServletRequest request);

    @PostMapping("/service/relationship/api/v1/free_gifts/get_pending")
    ResponseEntity<JsonNode> getPendingFreeGifts(HttpServletRequest request);

    @RequestMapping(path = "/service/relationship/api/v1/free_gifts/send", method = {RequestMethod.POST, RequestMethod.OPTIONS})
    ResponseEntity<JsonNode> sendFreeGift(HttpServletRequest request);

    @PostMapping("/service/relationship/api/v1/free_gifts/claim")
    ResponseEntity<JsonNode> claimFreeGift(HttpServletRequest request);

    @PostMapping("/service/relationship/api/v1/add_follow")
    ResponseEntity<JsonNode> relationshipAddFollow(HttpServletRequest request);

    @PostMapping("/service/relationship/api/v1/set_follow_name")
    ResponseEntity<JsonNode> relationshipSetFollowName(HttpServletRequest request);

    @PostMapping("/service/relationship/api/v1/delete_follow")
    ResponseEntity<JsonNode> relationshipDeleteFollow(HttpServletRequest request);
}
