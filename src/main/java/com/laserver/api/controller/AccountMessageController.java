package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface AccountMessageController {

    @PostMapping("/account/get_pending_messages")
    ResponseEntity<JsonNode> getPendingMessages(HttpServletRequest request);

    @PostMapping("/account/chat/send")
    ResponseEntity<JsonNode> sendChatMessage(HttpServletRequest request);

    @PostMapping({"/account/send", "/account/send_message"})
    ResponseEntity<JsonNode> sendMessage(HttpServletRequest request);

    @PostMapping("/account/give_candle")
    ResponseEntity<JsonNode> giveCandle(HttpServletRequest request);

    @PostMapping({"/account/claim_message_gift", "/account/claim_message_gifts"})
    ResponseEntity<JsonNode> claimMessageGift(HttpServletRequest request);
}
