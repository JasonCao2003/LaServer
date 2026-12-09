package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface MessageOperations {

    /**
     * {@code POST /service/message/api/v2/get_all}
     */
    ResponseEntity<JsonNode> getAllMessagesV2(LegacyApiRequest request);

    /**
     * {@code POST /service/message/api/v1/get_all}
     */
    ResponseEntity<JsonNode> getAllMessagesV1(LegacyApiRequest request);

    /**
     * {@code POST /service/message/api/v1/get}
     */
    ResponseEntity<JsonNode> getMessage(LegacyApiRequest request);

    /**
     * {@code POST /service/message/api/v1/mark_received}
     */
    ResponseEntity<JsonNode> markReceived(LegacyApiRequest request);

    /**
     * {@code POST /service/message/api/v1/mark_seen}
     */
    ResponseEntity<JsonNode> markSeen(LegacyApiRequest request);
}
