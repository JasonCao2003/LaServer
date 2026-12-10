package com.laserver.api.controller;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.service.TrustService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "信任与风控服务", description = "信任上限与 NPC/玩家羁绊查询接口")
@RestController
@RequiredArgsConstructor
public class TrustController {

    private final TrustService trustService;

    @Operation(summary = "获取受限行为上限（不存在时自动建号）")
    @PostMapping("/service/trust/api/v1/get_capped")
    public ResponseEntity<Map<String, Object>> getCapped(
            @RequestBody(required = false) UserSessionRequest req,
            HttpServletRequest request,
            @RequestHeader(value = "User-Agent", required = false) String userAgent) {
        String ip = request != null ? request.getRemoteAddr() : "0.0.0.0";
        return ResponseEntity.ok(trustService.getCapped(req, ip, userAgent));
    }

    @Operation(summary = "获取信任/羁绊状态")
    @PostMapping("/service/trust/api/v1/get")
    public ResponseEntity<Map<String, Object>> getTrust() {
        return ResponseEntity.ok(trustService.getTrust());
    }
}
