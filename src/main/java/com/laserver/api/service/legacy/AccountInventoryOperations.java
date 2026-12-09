package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountInventoryOperations {

    /**
     * {@code POST /account/consumable/get_consumable_defs}
     */
    ResponseEntity<JsonNode> getConsumableDefs(LegacyApiRequest request);

    /**
     * {@code POST /account/consumable/get_consumables}
     */
    ResponseEntity<JsonNode> getConsumables(LegacyApiRequest request);

    /**
     * {@code POST /account/consumable/consume_item1}
     */
    ResponseEntity<JsonNode> consumeItem1(LegacyApiRequest request);

    /**
     * {@code POST /account/get_unlocks}
     */
    ResponseEntity<JsonNode> getUnlocks(LegacyApiRequest request);

    /**
     * {@code POST /account/get_collectibles}
     */
    ResponseEntity<JsonNode> getCollectibles(LegacyApiRequest request);

    /**
     * {@code POST /account/wing_buffs/get}
     */
    ResponseEntity<JsonNode> getWingBuffs(LegacyApiRequest request);

    /**
     * {@code POST /account/wing_buffs/collect}
     */
    ResponseEntity<JsonNode> wingBuffsCollect(LegacyApiRequest request);

    /**
     * {@code POST /account/collect_collectible}
     */
    ResponseEntity<JsonNode> collectCollectible(LegacyApiRequest request);

    /**
     * {@code POST /account/wing_buffs/drop}
     */
    ResponseEntity<JsonNode> wingBuffsDrop(LegacyApiRequest request);

    /**
     * {@code POST /account/wing_buffs/deposit}
     */
    ResponseEntity<JsonNode> wingBuffsDeposit(LegacyApiRequest request);

    /**
     * {@code POST /account/wing_buffs/convert}
     */
    ResponseEntity<JsonNode> wingBuffsConvert(LegacyApiRequest request);

    /**
     * {@code POST /account/buff/get_buffs1}
     */
    ResponseEntity<JsonNode> getBuffs1(LegacyApiRequest request);

    /**
     * {@code POST /account/buff/get_buffs}
     */
    ResponseEntity<JsonNode> getBuffs(LegacyApiRequest request);

    /**
     * {@code POST /account/buff/remove_buff1}
     * {@code POST /account/buff/remove_buff}
     */
    ResponseEntity<JsonNode> removeBuff1(LegacyApiRequest request);

    /**
     * {@code POST /account/get_checkpoints}
     */
    ResponseEntity<JsonNode> getCheckpoints(LegacyApiRequest request);

    /**
     * {@code POST /account/consumable/get_consumables1}
     */
    ResponseEntity<JsonNode> getConsumables1(LegacyApiRequest request);

    /**
     * {@code POST /account/get_outfit}
     */
    ResponseEntity<JsonNode> getOutfit(LegacyApiRequest request);

    /**
     * {@code POST /account/get_level_pickups}
     */
    ResponseEntity<JsonNode> getLevelPickups(LegacyApiRequest request);

    /**
     * {@code POST /account/ack_collectible}
     */
    ResponseEntity<JsonNode> ackCollectible(LegacyApiRequest request);

    /**
     * {@code POST /account/buff/get_buff_defs}
     */
    ResponseEntity<JsonNode> getBuffDefs(LegacyApiRequest request);

    /**
     * {@code POST /account/set_outfit}
     */
    ResponseEntity<JsonNode> setOutfit(LegacyApiRequest request);

    /**
     * {@code POST /account/set_checkpoint}
     */
    ResponseEntity<JsonNode> setCheckpoint(LegacyApiRequest request);

    /**
     * {@code POST /account/collect_pickup_batch}
     */
    ResponseEntity<JsonNode> collectPickupBatch(LegacyApiRequest request);

    /**
     * {@code POST /account/ack_unlock}
     */
    ResponseEntity<JsonNode> ackUnlock(LegacyApiRequest request);

    /**
     * {@code POST /account/get_remote_outfit}
     */
    ResponseEntity<JsonNode> getRemoteOutfit(LegacyApiRequest request);
}
