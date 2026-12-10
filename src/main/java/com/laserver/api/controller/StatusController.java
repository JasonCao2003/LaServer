package com.laserver.api.controller;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.status.StatusUnlockAddRequest;
import com.laserver.api.dto.status.StatusUnlockDeleteRequest;
import com.laserver.api.service.StatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "状态解锁", description = "开门/开图状态解锁读写接口")
@RestController
@RequiredArgsConstructor
public class StatusController {

    private final StatusService statusService;

    @Operation(summary = "新增状态解锁")
    @PostMapping("/service/status/api/v1/add_unlock")
    public ResponseEntity<Map<String, Object>> addUnlock(
            @RequestBody(required = false) StatusUnlockAddRequest req) {
        return ResponseEntity.ok(statusService.addUnlock(req));
    }

    @Operation(summary = "删除状态解锁")
    @PostMapping("/service/status/api/v1/delete_unlock")
    public ResponseEntity<Map<String, Object>> deleteUnlock(
            @RequestBody(required = false) StatusUnlockDeleteRequest req) {
        return ResponseEntity.ok(statusService.deleteUnlock(req));
    }

    @Operation(summary = "查询状态解锁列表")
    @PostMapping("/service/status/api/v1/get_unlocks")
    public ResponseEntity<Map<String, Object>> getUnlocksStatus(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(statusService.getUnlocksStatus(req));
    }
}
