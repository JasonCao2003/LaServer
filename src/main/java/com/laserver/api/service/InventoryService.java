package com.laserver.api.service;

import com.laserver.api.dto.inventory.RemoveDyeRequest;

import java.util.Map;

public interface InventoryService {

    /**
     * {@code POST /service/inventory/api/v1/unlocks/remove_dye}
     */
    Map<String, Object> inventoryRemoveDye(RemoveDyeRequest req);
}
