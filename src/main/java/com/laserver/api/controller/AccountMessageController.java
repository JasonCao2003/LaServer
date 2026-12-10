package com.laserver.api.controller;

import com.laserver.api.dto.message.ClaimMessageGiftRequest;
import com.laserver.api.dto.message.GetPendingMessagesRequest;
import com.laserver.api.dto.message.GiveCandleRequest;
import com.laserver.api.dto.message.SendMessageRequest;
import com.laserver.api.service.AccountMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "账号消息与赠礼", description = "待收消息轮询、聊天指令、送蜡烛与领取礼物接口")
@RestController
@RequiredArgsConstructor
public class AccountMessageController {

    private final AccountMessageService accountMessageService;

    @Operation(summary = "获取待收消息（支持长轮询）")
    @PostMapping("/account/get_pending_messages")
    public ResponseEntity<Map<String, Object>> getPendingMessages(
            @RequestBody(required = false) GetPendingMessagesRequest req) {
        return ResponseEntity.ok(accountMessageService.getPendingMessages(req));
    }

    @Operation(summary = "发送聊天消息或GM指令")
    @PostMapping("/account/chat/send")
    public ResponseEntity<Map<String, Object>> sendChatMessage(
            @RequestBody(required = false) SendMessageRequest req) {
        return ResponseEntity.ok(accountMessageService.sendChatMessage(req));
    }

    @Operation(summary = "发送消息或好友赠礼")
    @PostMapping({"/account/send", "/account/send_message"})
    public ResponseEntity<Map<String, Object>> sendMessage(
            @RequestBody(required = false) SendMessageRequest req) {
        return ResponseEntity.ok(accountMessageService.sendMessage(req));
    }

    @Operation(summary = "送蜡烛（加好友/解锁好友树节点）")
    @PostMapping("/account/give_candle")
    public ResponseEntity<Map<String, Object>> giveCandle(
            @RequestBody(required = false) GiveCandleRequest req) {
        return ResponseEntity.ok(accountMessageService.giveCandle(req));
    }

    @Operation(summary = "领取好友赠礼")
    @PostMapping({"/account/claim_message_gift", "/account/claim_message_gifts"})
    public ResponseEntity<Map<String, Object>> claimMessageGift(
            @RequestBody(required = false) ClaimMessageGiftRequest req) {
        return ResponseEntity.ok(accountMessageService.claimMessageGift(req));
    }
}
