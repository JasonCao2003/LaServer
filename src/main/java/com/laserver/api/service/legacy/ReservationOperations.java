package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface ReservationOperations {

    /**
     * {@code POST /service/reservation/api/v1/reserve}
     */
    ResponseEntity<JsonNode> reserve(LegacyApiRequest request);
}
