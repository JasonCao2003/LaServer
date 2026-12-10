package com.laserver.api.controller;

import com.laserver.api.dto.auth.ResourceAuthTokenResponse;
import com.laserver.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "服务认证", description = "资源服务 Token 接口")
@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "获取资源 CDN 认证 Token")
    @PostMapping("/service/auth/api/v1/token")
    public ResponseEntity<ResourceAuthTokenResponse> getAuthToken() {
        return ResponseEntity.ok(authService.getAuthToken());
    }
}
