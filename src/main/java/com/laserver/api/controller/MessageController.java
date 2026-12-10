package com.laserver.api.controller;

import com.laserver.api.dto.message.MailboxListRequest;
import com.laserver.api.dto.message.MailboxMessageActionRequest;
import com.laserver.api.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "系统邮箱消息", description = "邮件列表、详情拉取、已接收与已读状态接口")
@RestController
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @Operation(summary = "获取全部邮件（v2，支持按客户端版本过滤）")
    @PostMapping("/service/message/api/v2/get_all")
    public ResponseEntity<Map<String, Object>> getAllMessagesV2(
            @RequestBody(required = false) MailboxListRequest req,
            @RequestHeader(value = "User-Agent", required = false) String userAgent) {
        return ResponseEntity.ok(messageService.getAllMessagesV2(req, userAgent));
    }

    @Operation(summary = "获取全部邮件（v1）")
    @PostMapping("/service/message/api/v1/get_all")
    public ResponseEntity<Map<String, Object>> getAllMessagesV1(
            @RequestBody(required = false) MailboxListRequest req) {
        return ResponseEntity.ok(messageService.getAllMessagesV1(req));
    }

    @Operation(summary = "获取邮件详情")
    @PostMapping("/service/message/api/v1/get")
    public ResponseEntity<Map<String, Object>> getMessage(
            @RequestBody(required = false) MailboxMessageActionRequest req,
            @RequestHeader(value = "User-Agent", required = false) String userAgent) {
        return ResponseEntity.ok(messageService.getMessage(req, userAgent));
    }

    @Operation(summary = "标记邮件已接收")
    @PostMapping("/service/message/api/v1/mark_received")
    public ResponseEntity<Map<String, Object>> markReceived(
            @RequestBody(required = false) MailboxMessageActionRequest req) {
        return ResponseEntity.ok(messageService.markReceived(req));
    }

    @Operation(summary = "标记邮件已读")
    @PostMapping("/service/message/api/v1/mark_seen")
    public ResponseEntity<Map<String, Object>> markSeen(
            @RequestBody(required = false) MailboxMessageActionRequest req) {
        return ResponseEntity.ok(messageService.markSeen(req));
    }
}
