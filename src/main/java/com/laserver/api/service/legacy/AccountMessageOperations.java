package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountMessageOperations {

    /**
     * {@code POST /account/get_pending_messages}
     */
    ResponseEntity<JsonNode> getPendingMessages(LegacyApiRequest request);

    /**
     * {@code POST /account/chat/send}
     */
    ResponseEntity<JsonNode> sendChatMessage(LegacyApiRequest request);

    /**
     * {@code POST /account/send}
     * {@code POST /account/send_message}
     */
    ResponseEntity<JsonNode> sendMessage(LegacyApiRequest request);

    /**
     * {@code POST /account/give_candle}
     */
    ResponseEntity<JsonNode> giveCandle(LegacyApiRequest request);

    /**
     * {@code POST /account/claim_message_gift}
     * {@code POST /account/claim_message_gifts}
     */
    ResponseEntity<JsonNode> claimMessageGift(LegacyApiRequest request);
}
