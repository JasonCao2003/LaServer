package com.laserver.api.service;

import com.laserver.api.dto.message.ClaimMessageGiftRequest;
import com.laserver.api.dto.message.GetPendingMessagesRequest;
import com.laserver.api.dto.message.GiveCandleRequest;
import com.laserver.api.dto.message.SendMessageRequest;

import java.util.Map;

public interface AccountMessageService {

    /**
     * {@code POST /account/get_pending_messages}
     */
    Map<String, Object> getPendingMessages(GetPendingMessagesRequest req);

    /**
     * {@code POST /account/chat/send}
     */
    Map<String, Object> sendChatMessage(SendMessageRequest req);

    /**
     * {@code POST /account/send}
     * {@code POST /account/send_message}
     */
    Map<String, Object> sendMessage(SendMessageRequest req);

    /**
     * {@code POST /account/give_candle}
     */
    Map<String, Object> giveCandle(GiveCandleRequest req);

    /**
     * {@code POST /account/claim_message_gift}
     * {@code POST /account/claim_message_gifts}
     */
    Map<String, Object> claimMessageGift(ClaimMessageGiftRequest req);
}
