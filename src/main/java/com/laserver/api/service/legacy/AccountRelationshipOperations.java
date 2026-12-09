package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountRelationshipOperations {

    /**
     * {@code POST /account/get_blocked_friends}
     */
    ResponseEntity<JsonNode> getBlockedFriends(LegacyApiRequest request);

    /**
     * {@code POST /account/set_friend_name}
     */
    ResponseEntity<JsonNode> setFriendName(LegacyApiRequest request);

    /**
     * {@code POST /account/set_friend_block}
     */
    ResponseEntity<JsonNode> setFriendBlock(LegacyApiRequest request);

    /**
     * {@code POST /account/get_external_friends}
     */
    ResponseEntity<JsonNode> getExternalFriends(LegacyApiRequest request);

    /**
     * {@code POST /account/serendipity/get}
     */
    ResponseEntity<JsonNode> getSerendipity(LegacyApiRequest request);

    /**
     * {@code POST /account/get_relationship_abilities}
     */
    ResponseEntity<JsonNode> getRelationshipAbilities(LegacyApiRequest request);

    /**
     * {@code POST /account/get_invites}
     */
    ResponseEntity<JsonNode> getInvites(LegacyApiRequest request);

    /**
     * {@code POST /account/get_online_friends}
     */
    ResponseEntity<JsonNode> getOnlineFriends(LegacyApiRequest request);

    /**
     * {@code POST/OPTIONS /account/get_friend_statues}
     */
    ResponseEntity<JsonNode> getFriendStatues(LegacyApiRequest request);

    /**
     * {@code POST /account/get_friends}
     */
    ResponseEntity<JsonNode> getFriends(LegacyApiRequest request);

    /**
     * {@code POST /account/trust/get_trust_tier_defs}
     */
    ResponseEntity<JsonNode> getTrustTierDefs(LegacyApiRequest request);

    /**
     * {@code POST /account/trust/get_trust_group_defs}
     */
    ResponseEntity<JsonNode> getTrustGroupDefs(LegacyApiRequest request);

    /**
     * {@code POST /account/trust/get_trust_activity_defs}
     */
    ResponseEntity<JsonNode> getTrustActivityDefs(LegacyApiRequest request);

    /**
     * {@code POST /account/create_invite}
     */
    ResponseEntity<JsonNode> createInvite(LegacyApiRequest request);

    /**
     * {@code POST /account/code/verify}
     */
    ResponseEntity<JsonNode> verifyInviteCode(LegacyApiRequest request);

    /**
     * {@code POST /account/check_invite}
     */
    ResponseEntity<JsonNode> checkInvite(LegacyApiRequest request);

    /**
     * {@code POST /account/accept_invite}
     */
    ResponseEntity<JsonNode> acceptInvite(LegacyApiRequest request);

    /**
     * {@code POST /account/delete_invite}
     */
    ResponseEntity<JsonNode> deleteInvite(LegacyApiRequest request);

    /**
     * {@code POST /account/remove_relationship_hint}
     */
    ResponseEntity<JsonNode> removeRelationshipHint(LegacyApiRequest request);
}
