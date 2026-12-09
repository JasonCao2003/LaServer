package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

public interface AccountShopController {

    @PostMapping("/account/get_shop")
    ResponseEntity<JsonNode> getShop(HttpServletRequest request);

    @PostMapping("/account/lootboxes/get")
    ResponseEntity<JsonNode> getLootboxes(HttpServletRequest request);

    @PostMapping("/account/lootboxes/redeem_box")
    ResponseEntity<JsonNode> redeemBox(HttpServletRequest request);

    @PostMapping("/account/get_generic_shops")
    ResponseEntity<JsonNode> getGenericShops(HttpServletRequest request);

    @PostMapping("/account/iaplist")
    ResponseEntity<JsonNode> iapList(HttpServletRequest request);

    @PostMapping("/account/commerce/receipt")
    ResponseEntity<JsonNode> commerceReceipt(HttpServletRequest request);

    @PostMapping("/account/commerce/fulfill")
    ResponseEntity<JsonNode> commerceFulfill(HttpServletRequest request);

    @PostMapping("/account/commerce/update")
    ResponseEntity<JsonNode> commerceUpdate(HttpServletRequest request);

    @RequestMapping(path = "/account/commerce/product_info", method = {RequestMethod.POST, RequestMethod.GET})
    ResponseEntity<JsonNode> commerceProductInfo(HttpServletRequest request);

    @PostMapping("/account/get_spirit_shops")
    ResponseEntity<JsonNode> getSpiritShops(HttpServletRequest request);

    @PostMapping("/account/purchase_spirit_shop_item")
    ResponseEntity<JsonNode> purchaseSpiritShopItem(HttpServletRequest request);

    @PostMapping("/account/purchase_event_buff")
    ResponseEntity<JsonNode> purchaseEventBuff(HttpServletRequest request);

    @PostMapping("/account/purchase_generic_shop_item")
    ResponseEntity<JsonNode> purchaseGenericShopItem(HttpServletRequest request);

    @PostMapping("/account/purchase_unlock")
    ResponseEntity<JsonNode> purchaseUnlock(HttpServletRequest request);

    @PostMapping("/account/get_generic_shop_item_tracking_info")
    ResponseEntity<JsonNode> getGenericShopItemTrackingInfo(HttpServletRequest request);

    @PostMapping("/account/purchase_dye")
    ResponseEntity<JsonNode> purchaseDye(HttpServletRequest request);
}
