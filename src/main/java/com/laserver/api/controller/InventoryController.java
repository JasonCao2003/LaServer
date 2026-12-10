package com.laserver.api.controller;

import com.laserver.api.dto.inventory.RemoveDyeRequest;
import com.laserver.api.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "库存服务", description = "物品染色等库存扩展接口")
@RestController
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @Operation(summary = "移除物品染色方案")
    @PostMapping("/service/inventory/api/v1/unlocks/remove_dye")
    public ResponseEntity<Map<String, Object>> inventoryRemoveDye(
            @RequestBody(required = false) RemoveDyeRequest req) {
        return ResponseEntity.ok(inventoryService.inventoryRemoveDye(req));
    }
}
