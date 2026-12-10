package com.laserver.api.service;

import com.laserver.api.dto.socialfeed.SocialFeedActionRequest;
import com.laserver.api.dto.socialfeed.SocialFeedCreateRequest;
import com.laserver.api.dto.socialfeed.SocialFeedGetByIdsRequest;
import com.laserver.api.dto.socialfeed.SocialFeedQueryRequest;

import java.util.Map;

public interface SocialFeedService {

    /**
     * {@code POST /service/social-feed/api/v2/get_curated_feeds}
     */
    Map<String, Object> getCuratedFeed(SocialFeedQueryRequest req);

    /**
     * {@code POST /service/social-feed/api/v1/get_user_feeds}
     */
    Map<String, Object> getUserFeedsV1(SocialFeedQueryRequest req);

    /**
     * {@code POST /service/social-feed/api/v1/get_by_ids}
     */
    Map<String, Object> getByIdsV1(SocialFeedGetByIdsRequest req);

    /**
     * {@code POST /service/social-feed/api/v1/create}
     */
    Map<String, Object> socialFeedCreate(SocialFeedCreateRequest req);

    /**
     * {@code POST /service/social-feed/api/v1/hide}
     */
    Map<String, Object> socialFeedHide(SocialFeedActionRequest req);

    /**
     * {@code POST /service/social-feed/api/v1/like}
     */
    Map<String, Object> like(SocialFeedActionRequest req);

    /**
     * {@code POST /service/social-feed/api/v1/super_like}
     */
    Map<String, Object> socialFeedSuperLike(SocialFeedActionRequest req);

    /**
     * {@code POST /service/social-feed/api/v1/delete}
     */
    Map<String, Object> socialFeedDelete(SocialFeedActionRequest req);

    /**
     * {@code POST /service/social-feed/api/v1/edit}
     */
    Map<String, Object> socialFeedEdit(SocialFeedActionRequest req);

    /**
     * {@code POST /service/social-feed/api/v1/get_reactions}
     */
    Map<String, Object> socialFeedGetReactions(SocialFeedActionRequest req);

    /**
     * {@code POST /service/social-feed/api/v2/comments}
     */
    Map<String, Object> socialFeedComments(SocialFeedActionRequest req);

    /**
     * {@code POST /service/social-feed/api/v1/report}
     */
    Map<String, Object> socialFeedReport(SocialFeedActionRequest req);

    /**
     * {@code POST /service/social-feed/api/v2/get_penpals}
     */
    Map<String, Object> socialFeedGetPenpals();

    /**
     * {@code POST /service/social-feed/api/v2/get_penpal_by_id}
     */
    Map<String, Object> socialFeedGetPenpalById(SocialFeedActionRequest req);
}
