package com.laserver.api.controller;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.service.InfractionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "违规状态服务", description = "账号违规处罚状态查询接口")
@RestController
@RequiredArgsConstructor
public class InfractionController {

    private final InfractionService infractionService;

    @Operation(summary = "查询账号违规状态")
    @PostMapping("/service/infraction/api/v1/get_infractions_status_decorated")
    public ResponseEntity<Map<String, Object>> getInfractionsStatusDecorated(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(infractionService.getInfractionsStatusDecorated(req));
    }
}
