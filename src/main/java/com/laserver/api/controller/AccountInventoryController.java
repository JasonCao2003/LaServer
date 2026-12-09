package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface AccountInventoryController {

    @PostMapping("/account/consumable/get_consumable_defs")
    ResponseEntity<JsonNode> getConsumableDefs(HttpServletRequest request);

    @PostMapping("/account/consumable/get_consumables")
    ResponseEntity<JsonNode> getConsumables(HttpServletRequest request);

    @PostMapping("/account/consumable/consume_item1")
    ResponseEntity<JsonNode> consumeItem1(HttpServletRequest request);

    @PostMapping("/account/get_unlocks")
    ResponseEntity<JsonNode> getUnlocks(HttpServletRequest request);

    @PostMapping("/account/get_collectibles")
    ResponseEntity<JsonNode> getCollectibles(HttpServletRequest request);

    @PostMapping("/account/wing_buffs/get")
    ResponseEntity<JsonNode> getWingBuffs(HttpServletRequest request);

    @PostMapping("/account/wing_buffs/collect")
    ResponseEntity<JsonNode> wingBuffsCollect(HttpServletRequest request);

    @PostMapping("/account/collect_collectible")
    ResponseEntity<JsonNode> collectCollectible(HttpServletRequest request);

    @PostMapping("/account/wing_buffs/drop")
    ResponseEntity<JsonNode> wingBuffsDrop(HttpServletRequest request);

    @PostMapping("/account/wing_buffs/deposit")
    ResponseEntity<JsonNode> wingBuffsDeposit(HttpServletRequest request);

    @PostMapping("/account/wing_buffs/convert")
    ResponseEntity<JsonNode> wingBuffsConvert(HttpServletRequest request);

    @PostMapping("/account/buff/get_buffs1")
    ResponseEntity<JsonNode> getBuffs1(HttpServletRequest request);

    @PostMapping("/account/buff/get_buffs")
    ResponseEntity<JsonNode> getBuffs(HttpServletRequest request);

    @PostMapping({"/account/buff/remove_buff1", "/account/buff/remove_buff"})
    ResponseEntity<JsonNode> removeBuff1(HttpServletRequest request);

    @PostMapping("/account/get_checkpoints")
    ResponseEntity<JsonNode> getCheckpoints(HttpServletRequest request);

    @PostMapping("/account/consumable/get_consumables1")
    ResponseEntity<JsonNode> getConsumables1(HttpServletRequest request);

    @PostMapping("/account/get_outfit")
    ResponseEntity<JsonNode> getOutfit(HttpServletRequest request);

    @PostMapping("/account/get_level_pickups")
    ResponseEntity<JsonNode> getLevelPickups(HttpServletRequest request);

    @PostMapping("/account/ack_collectible")
    ResponseEntity<JsonNode> ackCollectible(HttpServletRequest request);

    @PostMapping("/account/buff/get_buff_defs")
    ResponseEntity<JsonNode> getBuffDefs(HttpServletRequest request);

    @PostMapping("/account/set_outfit")
    ResponseEntity<JsonNode> setOutfit(HttpServletRequest request);

    @PostMapping("/account/set_checkpoint")
    ResponseEntity<JsonNode> setCheckpoint(HttpServletRequest request);

    @PostMapping("/account/collect_pickup_batch")
    ResponseEntity<JsonNode> collectPickupBatch(HttpServletRequest request);

    @PostMapping("/account/ack_unlock")
    ResponseEntity<JsonNode> ackUnlock(HttpServletRequest request);

    @PostMapping("/account/get_remote_outfit")
    ResponseEntity<JsonNode> getRemoteOutfit(HttpServletRequest request);
}
