package com.laserver.api.service;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.relationship.CreateInviteRequest;
import com.laserver.api.dto.relationship.FriendPageQueryRequest;
import com.laserver.api.dto.relationship.InviteTokenRequest;
import com.laserver.api.dto.relationship.MaxCountRequest;
import com.laserver.api.dto.relationship.RemoveRelationshipHintRequest;
import com.laserver.api.dto.relationship.SetFriendBlockRequest;
import com.laserver.api.dto.relationship.SetFriendNameRequest;
import com.laserver.api.dto.relationship.VerifyInviteCodeRequest;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

public interface AccountRelationshipService {

    Map<String, Object> getBlockedFriends(FriendPageQueryRequest req);

    Map<String, Object> setFriendName(SetFriendNameRequest req);

    Map<String, Object> setFriendBlock(SetFriendBlockRequest req);

    Map<String, Object> getExternalFriends(MaxCountRequest req);

    Map<String, Object> getSerendipity(MaxCountRequest req);

    Map<String, Object> getRelationshipAbilities(UserSessionRequest req, HttpServletRequest request);

    Map<String, Object> getInvites(UserSessionRequest req);

    Map<String, Object> getOnlineFriends(UserSessionRequest req);

    Map<String, Object> getFriendStatues(FriendPageQueryRequest req);

    Map<String, Object> getFriends(FriendPageQueryRequest req);

    Map<String, Object> getTrustTierDefs();

    Map<String, Object> getTrustGroupDefs(UserSessionRequest req);

    Map<String, Object> getTrustActivityDefs(UserSessionRequest req);

    Map<String, Object> createInvite(CreateInviteRequest req);

    Map<String, Object> verifyInviteCode(VerifyInviteCodeRequest req);

    Map<String, Object> checkInvite(InviteTokenRequest req);

    Map<String, Object> acceptInvite(InviteTokenRequest req);

    Map<String, Object> deleteInvite(InviteTokenRequest req);

    Map<String, Object> removeRelationshipHint(RemoveRelationshipHintRequest req);
}
