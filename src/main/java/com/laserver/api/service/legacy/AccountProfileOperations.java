package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountProfileOperations {

    /**
     * {@code POST /account/get_rank}
     */
    ResponseEntity<JsonNode> getRank(LegacyApiRequest request);

    /**
     * {@code POST /account/userdata}
     */
    ResponseEntity<JsonNode> getUserData(LegacyApiRequest request);

    /**
     * {@code POST /account/sync_user_data}
     */
    ResponseEntity<JsonNode> syncUserData(LegacyApiRequest request);

    /**
     * {@code POST /account/get_app_badge_number}
     */
    ResponseEntity<JsonNode> getAppBadgeNumber(LegacyApiRequest request);

    /**
     * {@code POST /account/set_device_token}
     */
    ResponseEntity<JsonNode> setDeviceToken(LegacyApiRequest request);
}
