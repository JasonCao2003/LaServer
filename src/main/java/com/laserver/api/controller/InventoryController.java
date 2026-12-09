package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface InventoryController {

    @PostMapping("/service/inventory/api/v1/unlocks/remove_dye")
    ResponseEntity<JsonNode> inventoryRemoveDye(HttpServletRequest request);
}
