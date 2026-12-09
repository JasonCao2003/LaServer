package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountMessageService {

    /**
     * {@code POST /account/get_pending_messages}
     */
    ResponseEntity<JsonNode> getPendingMessages(ApiRequest request);

    /**
     * {@code POST /account/chat/send}
     */
    ResponseEntity<JsonNode> sendChatMessage(ApiRequest request);

    /**
     * {@code POST /account/send}
     * {@code POST /account/send_message}
     */
    ResponseEntity<JsonNode> sendMessage(ApiRequest request);

    /**
     * {@code POST /account/give_candle}
     */
    ResponseEntity<JsonNode> giveCandle(ApiRequest request);

    /**
     * {@code POST /account/claim_message_gift}
     * {@code POST /account/claim_message_gifts}
     */
    ResponseEntity<JsonNode> claimMessageGift(ApiRequest request);
}
