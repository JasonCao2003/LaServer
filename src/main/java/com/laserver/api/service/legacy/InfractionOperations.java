package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface InfractionOperations {

    /**
     * {@code POST /service/infraction/api/v1/get_infractions_status_decorated}
     */
    ResponseEntity<JsonNode> getInfractionsStatusDecorated(LegacyApiRequest request);
}
