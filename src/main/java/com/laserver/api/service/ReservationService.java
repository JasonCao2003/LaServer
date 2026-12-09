package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface ReservationService {

    /**
     * {@code POST /service/reservation/api/v1/reserve}
     */
    ResponseEntity<JsonNode> reserve(ApiRequest request);
}
