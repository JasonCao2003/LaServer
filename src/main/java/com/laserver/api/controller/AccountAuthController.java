package com.laserver.api.controller;

import com.laserver.api.dto.auth.AccountCreateRequest;
import com.laserver.api.dto.auth.AccountLoginRequest;
import com.laserver.api.dto.auth.AuthCreateRequest;
import com.laserver.api.service.AccountAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "账号认证", description = "账号创建与登录鉴权接口")
@RestController
@RequiredArgsConstructor
public class AccountAuthController {

    private final AccountAuthService accountAuthService;

    @Operation(summary = "创建账号（新版客户端）")
    @PostMapping("/account/auth/create")
    public ResponseEntity<Map<String, Object>> authCreate(
            @RequestBody(required = false) AuthCreateRequest req,
            HttpServletRequest request) {
        return ResponseEntity.ok(accountAuthService.authCreate(req, request));
    }

    @Operation(summary = "创建账号（兼容旧版客户端）")
    @PostMapping("/account/create")
    public ResponseEntity<Map<String, Object>> createAccount(
            @RequestBody(required = false) AccountCreateRequest req,
            HttpServletRequest request) {
        return ResponseEntity.ok(accountAuthService.createAccount(req, request));
    }

    @Operation(summary = "账号登录（新版客户端）")
    @PostMapping("/account/auth/login")
    public ResponseEntity<Map<String, Object>> authLogin(
            @RequestBody(required = false) AccountLoginRequest req,
            HttpServletRequest request) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore().mustRevalidate())
                .header("Pragma", "no-cache")
                .body(accountAuthService.authLogin(req, request));
    }

    @Operation(summary = "账号登录（兼容旧版客户端）")
    @PostMapping("/account/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody(required = false) AccountLoginRequest req,
            HttpServletRequest request) {
        return ResponseEntity.ok(accountAuthService.login(req, request));
    }
}
