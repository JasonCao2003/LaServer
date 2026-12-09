package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountShopService {

    /**
     * {@code POST /account/get_shop}
     */
    ResponseEntity<JsonNode> getShop(ApiRequest request);

    /**
     * {@code POST /account/lootboxes/get}
     */
    ResponseEntity<JsonNode> getLootboxes(ApiRequest request);

    /**
     * {@code POST /account/lootboxes/redeem_box}
     */
    ResponseEntity<JsonNode> redeemBox(ApiRequest request);

    /**
     * {@code POST /account/get_generic_shops}
     */
    ResponseEntity<JsonNode> getGenericShops(ApiRequest request);

    /**
     * {@code POST /account/iaplist}
     */
    ResponseEntity<JsonNode> iapList(ApiRequest request);

    /**
     * {@code POST /account/commerce/receipt}
     */
    ResponseEntity<JsonNode> commerceReceipt(ApiRequest request);

    /**
     * {@code POST /account/commerce/fulfill}
     */
    ResponseEntity<JsonNode> commerceFulfill(ApiRequest request);

    /**
     * {@code POST /account/commerce/update}
     */
    ResponseEntity<JsonNode> commerceUpdate(ApiRequest request);

    /**
     * {@code POST/GET /account/commerce/product_info}
     */
    ResponseEntity<JsonNode> commerceProductInfo(ApiRequest request);

    /**
     * {@code POST /account/get_spirit_shops}
     */
    ResponseEntity<JsonNode> getSpiritShops(ApiRequest request);

    /**
     * {@code POST /account/purchase_spirit_shop_item}
     */
    ResponseEntity<JsonNode> purchaseSpiritShopItem(ApiRequest request);

    /**
     * {@code POST /account/purchase_event_buff}
     */
    ResponseEntity<JsonNode> purchaseEventBuff(ApiRequest request);

    /**
     * {@code POST /account/purchase_generic_shop_item}
     */
    ResponseEntity<JsonNode> purchaseGenericShopItem(ApiRequest request);

    /**
     * {@code POST /account/purchase_unlock}
     */
    ResponseEntity<JsonNode> purchaseUnlock(ApiRequest request);

    /**
     * {@code POST /account/get_generic_shop_item_tracking_info}
     */
    ResponseEntity<JsonNode> getGenericShopItemTrackingInfo(ApiRequest request);

    /**
     * {@code POST /account/purchase_dye}
     */
    ResponseEntity<JsonNode> purchaseDye(ApiRequest request);
}
