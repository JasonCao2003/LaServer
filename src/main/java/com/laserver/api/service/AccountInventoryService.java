package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountInventoryService {

    /**
     * {@code POST /account/consumable/get_consumable_defs}
     */
    ResponseEntity<JsonNode> getConsumableDefs(ApiRequest request);

    /**
     * {@code POST /account/consumable/get_consumables}
     */
    ResponseEntity<JsonNode> getConsumables(ApiRequest request);

    /**
     * {@code POST /account/consumable/consume_item1}
     */
    ResponseEntity<JsonNode> consumeItem1(ApiRequest request);

    /**
     * {@code POST /account/get_unlocks}
     */
    ResponseEntity<JsonNode> getUnlocks(ApiRequest request);

    /**
     * {@code POST /account/get_collectibles}
     */
    ResponseEntity<JsonNode> getCollectibles(ApiRequest request);

    /**
     * {@code POST /account/wing_buffs/get}
     */
    ResponseEntity<JsonNode> getWingBuffs(ApiRequest request);

    /**
     * {@code POST /account/wing_buffs/collect}
     */
    ResponseEntity<JsonNode> wingBuffsCollect(ApiRequest request);

    /**
     * {@code POST /account/collect_collectible}
     */
    ResponseEntity<JsonNode> collectCollectible(ApiRequest request);

    /**
     * {@code POST /account/wing_buffs/drop}
     */
    ResponseEntity<JsonNode> wingBuffsDrop(ApiRequest request);

    /**
     * {@code POST /account/wing_buffs/deposit}
     */
    ResponseEntity<JsonNode> wingBuffsDeposit(ApiRequest request);

    /**
     * {@code POST /account/wing_buffs/convert}
     */
    ResponseEntity<JsonNode> wingBuffsConvert(ApiRequest request);

    /**
     * {@code POST /account/buff/get_buffs1}
     */
    ResponseEntity<JsonNode> getBuffs1(ApiRequest request);

    /**
     * {@code POST /account/buff/get_buffs}
     */
    ResponseEntity<JsonNode> getBuffs(ApiRequest request);

    /**
     * {@code POST /account/buff/remove_buff1}
     * {@code POST /account/buff/remove_buff}
     */
    ResponseEntity<JsonNode> removeBuff1(ApiRequest request);

    /**
     * {@code POST /account/get_checkpoints}
     */
    ResponseEntity<JsonNode> getCheckpoints(ApiRequest request);

    /**
     * {@code POST /account/consumable/get_consumables1}
     */
    ResponseEntity<JsonNode> getConsumables1(ApiRequest request);

    /**
     * {@code POST /account/get_outfit}
     */
    ResponseEntity<JsonNode> getOutfit(ApiRequest request);

    /**
     * {@code POST /account/get_level_pickups}
     */
    ResponseEntity<JsonNode> getLevelPickups(ApiRequest request);

    /**
     * {@code POST /account/ack_collectible}
     */
    ResponseEntity<JsonNode> ackCollectible(ApiRequest request);

    /**
     * {@code POST /account/buff/get_buff_defs}
     */
    ResponseEntity<JsonNode> getBuffDefs(ApiRequest request);

    /**
     * {@code POST /account/set_outfit}
     */
    ResponseEntity<JsonNode> setOutfit(ApiRequest request);

    /**
     * {@code POST /account/set_checkpoint}
     */
    ResponseEntity<JsonNode> setCheckpoint(ApiRequest request);

    /**
     * {@code POST /account/collect_pickup_batch}
     */
    ResponseEntity<JsonNode> collectPickupBatch(ApiRequest request);

    /**
     * {@code POST /account/ack_unlock}
     */
    ResponseEntity<JsonNode> ackUnlock(ApiRequest request);

    /**
     * {@code POST /account/get_remote_outfit}
     */
    ResponseEntity<JsonNode> getRemoteOutfit(ApiRequest request);
}
