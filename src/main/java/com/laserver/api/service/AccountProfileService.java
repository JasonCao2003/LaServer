package com.laserver.api.service;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.profile.UserDataSyncRequest;

import java.util.Map;

public interface AccountProfileService {

    /**
     * {@code POST /account/get_rank}
     */
    Map<String, Object> getRank(UserSessionRequest req);

    /**
     * {@code POST /account/userdata}
     */
    Map<String, Object> getUserData(UserDataSyncRequest req);

    /**
     * {@code POST /account/sync_user_data}
     */
    Map<String, Object> syncUserData(UserDataSyncRequest req);

    /**
     * {@code POST /account/get_app_badge_number}
     */
    Map<String, Object> getAppBadgeNumber(UserSessionRequest req);

    /**
     * {@code POST /account/set_device_token}
     */
    Map<String, Object> setDeviceToken();
}
