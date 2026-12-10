package com.laserver.api.service;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.relationship.BoatFollowRequest;
import com.laserver.api.dto.relationship.ClaimFreeGiftRequest;
import com.laserver.api.dto.relationship.SendFreeGiftRequest;
import com.laserver.api.dto.relationship.UpdateConstellationPagesRequest;

import java.util.Map;

public interface RelationshipService {

    Map<String, Object> getAllFriendGist();

    Map<String, Object> getFollowerCount(UserSessionRequest req);

    Map<String, Object> updateFriendConstellationPages(UpdateConstellationPagesRequest req);

    Map<String, Object> getPendingFreeGifts(UserSessionRequest req);

    Map<String, Object> sendFreeGift(SendFreeGiftRequest req);

    Map<String, Object> claimFreeGift(ClaimFreeGiftRequest req);

    Map<String, Object> relationshipAddFollow(BoatFollowRequest req);

    Map<String, Object> relationshipSetFollowName(BoatFollowRequest req);

    Map<String, Object> relationshipDeleteFollow(BoatFollowRequest req);
}
