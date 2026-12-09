package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface StageOperations {

    /**
     * {@code POST /service/stage/api/v1/get}
     */
    ResponseEntity<JsonNode> getStage(LegacyApiRequest request);

    /**
     * {@code POST /service/stage/api/v1/set}
     */
    ResponseEntity<JsonNode> setStage(LegacyApiRequest request);

    /**
     * {@code POST /service/stage/api/v1/friends_in_apartments}
     */
    ResponseEntity<JsonNode> friendsInApartments(LegacyApiRequest request);

    /**
     * {@code POST /service/stage/api/v1/leave_apartment}
     */
    ResponseEntity<JsonNode> leaveApartment(LegacyApiRequest request);

    /**
     * {@code POST /service/stage/api/v1/update_apartment_status}
     */
    ResponseEntity<JsonNode> updateApartmentStatus(LegacyApiRequest request);
}
