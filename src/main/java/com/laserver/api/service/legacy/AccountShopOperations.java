package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountShopOperations {

    /**
     * {@code POST /account/get_shop}
     */
    ResponseEntity<JsonNode> getShop(LegacyApiRequest request);

    /**
     * {@code POST /account/lootboxes/get}
     */
    ResponseEntity<JsonNode> getLootboxes(LegacyApiRequest request);

    /**
     * {@code POST /account/lootboxes/redeem_box}
     */
    ResponseEntity<JsonNode> redeemBox(LegacyApiRequest request);

    /**
     * {@code POST /account/get_generic_shops}
     */
    ResponseEntity<JsonNode> getGenericShops(LegacyApiRequest request);

    /**
     * {@code POST /account/iaplist}
     */
    ResponseEntity<JsonNode> iapList(LegacyApiRequest request);

    /**
     * {@code POST /account/commerce/receipt}
     */
    ResponseEntity<JsonNode> commerceReceipt(LegacyApiRequest request);

    /**
     * {@code POST /account/commerce/fulfill}
     */
    ResponseEntity<JsonNode> commerceFulfill(LegacyApiRequest request);

    /**
     * {@code POST /account/commerce/update}
     */
    ResponseEntity<JsonNode> commerceUpdate(LegacyApiRequest request);

    /**
     * {@code POST/GET /account/commerce/product_info}
     */
    ResponseEntity<JsonNode> commerceProductInfo(LegacyApiRequest request);

    /**
     * {@code POST /account/get_spirit_shops}
     */
    ResponseEntity<JsonNode> getSpiritShops(LegacyApiRequest request);

    /**
     * {@code POST /account/purchase_spirit_shop_item}
     */
    ResponseEntity<JsonNode> purchaseSpiritShopItem(LegacyApiRequest request);

    /**
     * {@code POST /account/purchase_event_buff}
     */
    ResponseEntity<JsonNode> purchaseEventBuff(LegacyApiRequest request);

    /**
     * {@code POST /account/purchase_generic_shop_item}
     */
    ResponseEntity<JsonNode> purchaseGenericShopItem(LegacyApiRequest request);

    /**
     * {@code POST /account/purchase_unlock}
     */
    ResponseEntity<JsonNode> purchaseUnlock(LegacyApiRequest request);

    /**
     * {@code POST /account/get_generic_shop_item_tracking_info}
     */
    ResponseEntity<JsonNode> getGenericShopItemTrackingInfo(LegacyApiRequest request);

    /**
     * {@code POST /account/purchase_dye}
     */
    ResponseEntity<JsonNode> purchaseDye(LegacyApiRequest request);
}
