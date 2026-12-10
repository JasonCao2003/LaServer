package com.laserver.api.controller;

import com.laserver.api.dto.starwatch.StarwatchAuthRequest;
import com.laserver.api.service.StarwatchAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "Starwatch 认证", description = "MQTT 遥测认证与权限下发接口")
@RestController
@RequiredArgsConstructor
public class StarwatchAuthController {

    private final StarwatchAuthService starwatchAuthService;

    @Operation(summary = "Starwatch MQTT 认证")
    @PostMapping("/starwatch/auth/api/v1/auth")
    public ResponseEntity<Map<String, Object>> authenticate(
            @RequestBody(required = false) StarwatchAuthRequest req) {
        return ResponseEntity.ok(starwatchAuthService.authenticate(req));
    }
}
