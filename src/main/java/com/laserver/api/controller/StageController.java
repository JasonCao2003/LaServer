package com.laserver.api.controller;

import com.laserver.api.dto.stage.StageGetRequest;
import com.laserver.api.dto.stage.StageSetRequest;
import com.laserver.api.service.StageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "共享空间与公寓", description = "共享空间道具摆放存取与公寓状态接口")
@RestController
@RequiredArgsConstructor
public class StageController {

    private final StageService stageService;

    @Operation(summary = "获取共享空间摆放物品")
    @PostMapping("/service/stage/api/v1/get")
    public ResponseEntity<Map<String, Object>> getStage(
            @RequestBody(required = false) StageGetRequest req) {
        return ResponseEntity.ok(stageService.getStage(req));
    }

    @Operation(summary = "保存共享空间摆放物品")
    @PostMapping("/service/stage/api/v1/set")
    public ResponseEntity<Map<String, Object>> setStage(
            @RequestBody(required = false) StageSetRequest req) {
        return ResponseEntity.ok(stageService.setStage(req));
    }

    @Operation(summary = "获取公寓内的好友列表")
    @PostMapping("/service/stage/api/v1/friends_in_apartments")
    public ResponseEntity<Map<String, Object>> friendsInApartments() {
        return ResponseEntity.ok(stageService.friendsInApartments());
    }

    @Operation(summary = "离开公寓")
    @PostMapping("/service/stage/api/v1/leave_apartment")
    public ResponseEntity<Map<String, Object>> leaveApartment() {
        return ResponseEntity.ok(stageService.leaveApartment());
    }

    @Operation(summary = "更新公寓状态")
    @PostMapping("/service/stage/api/v1/update_apartment_status")
    public ResponseEntity<Map<String, Object>> updateApartmentStatus() {
        return ResponseEntity.ok(stageService.updateApartmentStatus());
    }
}
