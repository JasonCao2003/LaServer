package com.laserver.api.controller;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.inventory.BuffRemoveRequest;
import com.laserver.api.dto.inventory.CollectCollectibleRequest;
import com.laserver.api.dto.inventory.CollectPickupBatchRequest;
import com.laserver.api.dto.inventory.ConsumeItemRequest;
import com.laserver.api.dto.inventory.LevelPickupsRequest;
import com.laserver.api.dto.inventory.RemoteOutfitRequest;
import com.laserver.api.dto.inventory.SetCheckpointRequest;
import com.laserver.api.dto.inventory.SetOutfitRequest;
import com.laserver.api.dto.inventory.UnlockAckRequest;
import com.laserver.api.dto.inventory.WingBuffDepositRequest;
import com.laserver.api.dto.inventory.WingBuffNamesRequest;
import com.laserver.api.service.AccountInventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "物品与装扮库存", description = "消耗品、魔法、Buff、光翼、动作、解锁、神坛、装扮与关卡拾取接口")
@RestController
@RequiredArgsConstructor
public class AccountInventoryController {

    private final AccountInventoryService accountInventoryService;

    @Operation(summary = "获取魔法（消耗品）定义")
    @PostMapping("/account/consumable/get_consumable_defs")
    public ResponseEntity<Map<String, Object>> getConsumableDefs() {
        return ResponseEntity.ok(accountInventoryService.getConsumableDefs());
    }

    @Operation(summary = "获取用户消耗品背包")
    @PostMapping("/account/consumable/get_consumables")
    public ResponseEntity<Map<String, Object>> getConsumables(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountInventoryService.getConsumables(req));
    }

    @Operation(summary = "获取用户消耗品背包（v1）")
    @PostMapping("/account/consumable/get_consumables1")
    public ResponseEntity<Map<String, Object>> getConsumables1(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountInventoryService.getConsumables1(req));
    }

    @Operation(summary = "使用魔法（消耗品）")
    @PostMapping("/account/consumable/consume_item1")
    public ResponseEntity<Map<String, Object>> consumeItem1(
            @RequestBody(required = false) ConsumeItemRequest req) {
        return ResponseEntity.ok(accountInventoryService.consumeItem1(req));
    }

    @Operation(summary = "获取用户解锁物品列表")
    @PostMapping("/account/get_unlocks")
    public ResponseEntity<Map<String, Object>> getUnlocks(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountInventoryService.getUnlocks(req));
    }

    @Operation(summary = "确认解锁物品")
    @PostMapping("/account/ack_unlock")
    public ResponseEntity<Map<String, Object>> ackUnlock(
            @RequestBody(required = false) UnlockAckRequest req) {
        return ResponseEntity.ok(accountInventoryService.ackUnlock(req));
    }

    @Operation(summary = "获取收藏品（动作）列表")
    @PostMapping("/account/get_collectibles")
    public ResponseEntity<Map<String, Object>> getCollectibles(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountInventoryService.getCollectibles(req));
    }

    @Operation(summary = "收集/升级收藏品（动作）")
    @PostMapping("/account/collect_collectible")
    public ResponseEntity<Map<String, Object>> collectCollectible(
            @RequestBody(required = false) CollectCollectibleRequest req) {
        return ResponseEntity.ok(accountInventoryService.collectCollectible(req));
    }

    @Operation(summary = "确认收藏品")
    @PostMapping("/account/ack_collectible")
    public ResponseEntity<Map<String, Object>> ackCollectible() {
        return ResponseEntity.ok(accountInventoryService.ackCollectible());
    }

    @Operation(summary = "获取光翼列表")
    @PostMapping("/account/wing_buffs/get")
    public ResponseEntity<Map<String, Object>> getWingBuffs(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountInventoryService.getWingBuffs(req));
    }

    @Operation(summary = "收集光翼")
    @PostMapping("/account/wing_buffs/collect")
    public ResponseEntity<Map<String, Object>> wingBuffsCollect(
            @RequestBody(required = false) WingBuffNamesRequest req) {
        return ResponseEntity.ok(accountInventoryService.wingBuffsCollect(req));
    }

    @Operation(summary = "掉落光翼")
    @PostMapping("/account/wing_buffs/drop")
    public ResponseEntity<Map<String, Object>> wingBuffsDrop(
            @RequestBody(required = false) WingBuffNamesRequest req) {
        return ResponseEntity.ok(accountInventoryService.wingBuffsDrop(req));
    }

    @Operation(summary = "献祭光翼")
    @PostMapping("/account/wing_buffs/deposit")
    public ResponseEntity<Map<String, Object>> wingBuffsDeposit(
            @RequestBody(required = false) WingBuffDepositRequest req) {
        return ResponseEntity.ok(accountInventoryService.wingBuffsDeposit(req));
    }

    @Operation(summary = "光翼折算升华蜡烛")
    @PostMapping("/account/wing_buffs/convert")
    public ResponseEntity<Map<String, Object>> wingBuffsConvert(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountInventoryService.wingBuffsConvert(req));
    }

    @Operation(summary = "获取 Buff 定义")
    @PostMapping("/account/buff/get_buff_defs")
    public ResponseEntity<Map<String, Object>> getBuffDefs() {
        return ResponseEntity.ok(accountInventoryService.getBuffDefs());
    }

    @Operation(summary = "获取当前生效 Buff（v1）")
    @PostMapping("/account/buff/get_buffs1")
    public ResponseEntity<Map<String, Object>> getBuffs1(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountInventoryService.getBuffs1(req));
    }

    @Operation(summary = "获取当前生效 Buff")
    @PostMapping("/account/buff/get_buffs")
    public ResponseEntity<Map<String, Object>> getBuffs(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountInventoryService.getBuffs(req));
    }

    @Operation(summary = "移除 Buff")
    @PostMapping({"/account/buff/remove_buff1", "/account/buff/remove_buff"})
    public ResponseEntity<Map<String, Object>> removeBuff1(
            @RequestBody(required = false) BuffRemoveRequest req) {
        return ResponseEntity.ok(accountInventoryService.removeBuff1(req));
    }

    @Operation(summary = "获取神坛检查点")
    @PostMapping("/account/get_checkpoints")
    public ResponseEntity<Map<String, Object>> getCheckpoints(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountInventoryService.getCheckpoints(req));
    }

    @Operation(summary = "更新神坛检查点")
    @PostMapping("/account/set_checkpoint")
    public ResponseEntity<Map<String, Object>> setCheckpoint(
            @RequestBody(required = false) SetCheckpointRequest req) {
        return ResponseEntity.ok(accountInventoryService.setCheckpoint(req));
    }

    @Operation(summary = "获取当前装扮")
    @PostMapping("/account/get_outfit")
    public ResponseEntity<Map<String, Object>> getOutfit(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountInventoryService.getOutfit(req));
    }

    @Operation(summary = "保存当前装扮")
    @PostMapping("/account/set_outfit")
    public ResponseEntity<Map<String, Object>> setOutfit(
            @RequestBody(required = false) SetOutfitRequest req) {
        return ResponseEntity.ok(accountInventoryService.setOutfit(req));
    }

    @Operation(summary = "获取目标玩家外观装扮")
    @PostMapping("/account/get_remote_outfit")
    public ResponseEntity<Map<String, Object>> getRemoteOutfit(
            @RequestBody(required = false) RemoteOutfitRequest req) {
        return ResponseEntity.ok(accountInventoryService.getRemoteOutfit(req));
    }

    @Operation(summary = "获取关卡拾取物与发射器")
    @PostMapping("/account/get_level_pickups")
    public ResponseEntity<Map<String, Object>> getLevelPickups(
            @RequestBody(required = false) LevelPickupsRequest req) {
        return ResponseEntity.ok(accountInventoryService.getLevelPickups(req));
    }

    @Operation(summary = "批量收集关卡烛火")
    @PostMapping("/account/collect_pickup_batch")
    public ResponseEntity<Map<String, Object>> collectPickupBatch(
            @RequestBody(required = false) CollectPickupBatchRequest req) {
        return ResponseEntity.ok(accountInventoryService.collectPickupBatch(req));
    }
}
