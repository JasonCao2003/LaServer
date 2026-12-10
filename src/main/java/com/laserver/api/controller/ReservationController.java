package com.laserver.api.controller;

import com.laserver.api.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "座位预约服务", description = "长椅/音乐会等活动座位预约接口")
@RestController
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @Operation(summary = "预约座位")
    @PostMapping("/service/reservation/api/v1/reserve")
    public ResponseEntity<Map<String, Object>> reserve() {
        return ResponseEntity.ok(reservationService.reserve());
    }
}
