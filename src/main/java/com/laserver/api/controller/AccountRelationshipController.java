package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

public interface AccountRelationshipController {

    @PostMapping("/account/get_blocked_friends")
    ResponseEntity<JsonNode> getBlockedFriends(HttpServletRequest request);

    @PostMapping("/account/set_friend_name")
    ResponseEntity<JsonNode> setFriendName(HttpServletRequest request);

    @PostMapping("/account/set_friend_block")
    ResponseEntity<JsonNode> setFriendBlock(HttpServletRequest request);

    @PostMapping("/account/get_external_friends")
    ResponseEntity<JsonNode> getExternalFriends(HttpServletRequest request);

    @PostMapping("/account/serendipity/get")
    ResponseEntity<JsonNode> getSerendipity(HttpServletRequest request);

    @PostMapping("/account/get_relationship_abilities")
    ResponseEntity<JsonNode> getRelationshipAbilities(HttpServletRequest request);

    @PostMapping("/account/get_invites")
    ResponseEntity<JsonNode> getInvites(HttpServletRequest request);

    @PostMapping("/account/get_online_friends")
    ResponseEntity<JsonNode> getOnlineFriends(HttpServletRequest request);

    @RequestMapping(path = "/account/get_friend_statues", method = {RequestMethod.POST, RequestMethod.OPTIONS})
    ResponseEntity<JsonNode> getFriendStatues(HttpServletRequest request);

    @PostMapping("/account/get_friends")
    ResponseEntity<JsonNode> getFriends(HttpServletRequest request);

    @PostMapping("/account/trust/get_trust_tier_defs")
    ResponseEntity<JsonNode> getTrustTierDefs(HttpServletRequest request);

    @PostMapping("/account/trust/get_trust_group_defs")
    ResponseEntity<JsonNode> getTrustGroupDefs(HttpServletRequest request);

    @PostMapping("/account/trust/get_trust_activity_defs")
    ResponseEntity<JsonNode> getTrustActivityDefs(HttpServletRequest request);

    @PostMapping("/account/create_invite")
    ResponseEntity<JsonNode> createInvite(HttpServletRequest request);

    @PostMapping("/account/code/verify")
    ResponseEntity<JsonNode> verifyInviteCode(HttpServletRequest request);

    @PostMapping("/account/check_invite")
    ResponseEntity<JsonNode> checkInvite(HttpServletRequest request);

    @PostMapping("/account/accept_invite")
    ResponseEntity<JsonNode> acceptInvite(HttpServletRequest request);

    @PostMapping("/account/delete_invite")
    ResponseEntity<JsonNode> deleteInvite(HttpServletRequest request);

    @PostMapping("/account/remove_relationship_hint")
    ResponseEntity<JsonNode> removeRelationshipHint(HttpServletRequest request);
}
