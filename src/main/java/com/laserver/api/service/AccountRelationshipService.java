package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountRelationshipService {

    /**
     * {@code POST /account/get_blocked_friends}
     */
    ResponseEntity<JsonNode> getBlockedFriends(ApiRequest request);

    /**
     * {@code POST /account/set_friend_name}
     */
    ResponseEntity<JsonNode> setFriendName(ApiRequest request);

    /**
     * {@code POST /account/set_friend_block}
     */
    ResponseEntity<JsonNode> setFriendBlock(ApiRequest request);

    /**
     * {@code POST /account/get_external_friends}
     */
    ResponseEntity<JsonNode> getExternalFriends(ApiRequest request);

    /**
     * {@code POST /account/serendipity/get}
     */
    ResponseEntity<JsonNode> getSerendipity(ApiRequest request);

    /**
     * {@code POST /account/get_relationship_abilities}
     */
    ResponseEntity<JsonNode> getRelationshipAbilities(ApiRequest request);

    /**
     * {@code POST /account/get_invites}
     */
    ResponseEntity<JsonNode> getInvites(ApiRequest request);

    /**
     * {@code POST /account/get_online_friends}
     */
    ResponseEntity<JsonNode> getOnlineFriends(ApiRequest request);

    /**
     * {@code POST/OPTIONS /account/get_friend_statues}
     */
    ResponseEntity<JsonNode> getFriendStatues(ApiRequest request);

    /**
     * {@code POST /account/get_friends}
     */
    ResponseEntity<JsonNode> getFriends(ApiRequest request);

    /**
     * {@code POST /account/trust/get_trust_tier_defs}
     */
    ResponseEntity<JsonNode> getTrustTierDefs(ApiRequest request);

    /**
     * {@code POST /account/trust/get_trust_group_defs}
     */
    ResponseEntity<JsonNode> getTrustGroupDefs(ApiRequest request);

    /**
     * {@code POST /account/trust/get_trust_activity_defs}
     */
    ResponseEntity<JsonNode> getTrustActivityDefs(ApiRequest request);

    /**
     * {@code POST /account/create_invite}
     */
    ResponseEntity<JsonNode> createInvite(ApiRequest request);

    /**
     * {@code POST /account/code/verify}
     */
    ResponseEntity<JsonNode> verifyInviteCode(ApiRequest request);

    /**
     * {@code POST /account/check_invite}
     */
    ResponseEntity<JsonNode> checkInvite(ApiRequest request);

    /**
     * {@code POST /account/accept_invite}
     */
    ResponseEntity<JsonNode> acceptInvite(ApiRequest request);

    /**
     * {@code POST /account/delete_invite}
     */
    ResponseEntity<JsonNode> deleteInvite(ApiRequest request);

    /**
     * {@code POST /account/remove_relationship_hint}
     */
    ResponseEntity<JsonNode> removeRelationshipHint(ApiRequest request);
}
