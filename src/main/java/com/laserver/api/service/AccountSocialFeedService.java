package com.laserver.api.service;

import com.laserver.api.dto.socialfeed.SocialFeedActionRequest;
import com.laserver.api.dto.socialfeed.SocialFeedCreateRequest;
import com.laserver.api.dto.socialfeed.SocialFeedQueryRequest;

import java.util.Map;

public interface AccountSocialFeedService {

    /**
     * {@code POST /account/social_feed/create}
     */
    Map<String, Object> createSocialFeed(SocialFeedCreateRequest req);

    /**
     * {@code POST /account/social_feed/get_user_feeds}
     */
    Map<String, Object> getUserFeeds(SocialFeedQueryRequest req);

    /**
     * {@code POST /account/social_feed/get_curated_feeds}
     */
    Map<String, Object> getCuratedFeeds(SocialFeedQueryRequest req);

    /**
     * {@code POST /account/social_feed/get_reactions}
     */
    Map<String, Object> getSocialFeedReactions(SocialFeedActionRequest req);

    /**
     * {@code POST /account/social_feed/like}
     */
    Map<String, Object> socialFeedLike(SocialFeedActionRequest req);

    /**
     * {@code POST /account/social_feed/delete}
     */
    Map<String, Object> deleteSocialFeed(SocialFeedActionRequest req);
}
