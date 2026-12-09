package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface InventoryOperations {

    /**
     * {@code POST /service/inventory/api/v1/unlocks/remove_dye}
     */
    ResponseEntity<JsonNode> inventoryRemoveDye(LegacyApiRequest request);
}
