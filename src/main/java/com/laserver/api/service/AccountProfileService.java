package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountProfileService {

    /**
     * {@code POST /account/get_rank}
     */
    ResponseEntity<JsonNode> getRank(ApiRequest request);

    /**
     * {@code POST /account/userdata}
     */
    ResponseEntity<JsonNode> getUserData(ApiRequest request);

    /**
     * {@code POST /account/sync_user_data}
     */
    ResponseEntity<JsonNode> syncUserData(ApiRequest request);

    /**
     * {@code POST /account/get_app_badge_number}
     */
    ResponseEntity<JsonNode> getAppBadgeNumber(ApiRequest request);

    /**
     * {@code POST /account/set_device_token}
     */
    ResponseEntity<JsonNode> setDeviceToken(ApiRequest request);
}
