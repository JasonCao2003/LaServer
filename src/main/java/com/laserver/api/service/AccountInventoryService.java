package com.laserver.api.service;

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

import java.util.Map;

public interface AccountInventoryService {

    Map<String, Object> getConsumableDefs();

    Map<String, Object> getConsumables(UserSessionRequest req);

    Map<String, Object> getConsumables1(UserSessionRequest req);

    Map<String, Object> consumeItem1(ConsumeItemRequest req);

    Map<String, Object> getUnlocks(UserSessionRequest req);

    Map<String, Object> ackUnlock(UnlockAckRequest req);

    Map<String, Object> getCollectibles(UserSessionRequest req);

    Map<String, Object> collectCollectible(CollectCollectibleRequest req);

    Map<String, Object> ackCollectible();

    Map<String, Object> getWingBuffs(UserSessionRequest req);

    Map<String, Object> wingBuffsCollect(WingBuffNamesRequest req);

    Map<String, Object> wingBuffsDrop(WingBuffNamesRequest req);

    Map<String, Object> wingBuffsDeposit(WingBuffDepositRequest req);

    Map<String, Object> wingBuffsConvert(UserSessionRequest req);

    Map<String, Object> getBuffDefs();

    Map<String, Object> getBuffs(UserSessionRequest req);

    Map<String, Object> getBuffs1(UserSessionRequest req);

    Map<String, Object> removeBuff1(BuffRemoveRequest req);

    Map<String, Object> getCheckpoints(UserSessionRequest req);

    Map<String, Object> setCheckpoint(SetCheckpointRequest req);

    Map<String, Object> getOutfit(UserSessionRequest req);

    Map<String, Object> setOutfit(SetOutfitRequest req);

    Map<String, Object> getRemoteOutfit(RemoteOutfitRequest req);

    Map<String, Object> getLevelPickups(LevelPickupsRequest req);

    Map<String, Object> collectPickupBatch(CollectPickupBatchRequest req);
}
