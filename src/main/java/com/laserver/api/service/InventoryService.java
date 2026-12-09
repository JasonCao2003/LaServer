package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface InventoryService {

    /**
     * {@code POST /service/inventory/api/v1/unlocks/remove_dye}
     */
    ResponseEntity<JsonNode> inventoryRemoveDye(ApiRequest request);
}
