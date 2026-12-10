package com.laserver.api.service;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.shop.CommerceRequest;
import com.laserver.api.dto.shop.GenericShopTrackingRequest;
import com.laserver.api.dto.shop.PurchaseDyeRequest;
import com.laserver.api.dto.shop.PurchaseEventBuffRequest;
import com.laserver.api.dto.shop.PurchaseGenericShopItemRequest;
import com.laserver.api.dto.shop.PurchaseSpiritShopItemRequest;
import com.laserver.api.dto.shop.PurchaseUnlockRequest;
import com.laserver.api.dto.shop.RedeemBoxRequest;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

public interface AccountShopService {

    Map<String, Object> getShop(UserSessionRequest req);

    Map<String, Object> getLootboxes(UserSessionRequest req);

    Map<String, Object> redeemBox(RedeemBoxRequest req);

    Map<String, Object> getGenericShops();

    String iapList();

    Map<String, Object> commerceReceipt(CommerceRequest req);

    Map<String, Object> commerceFulfill(CommerceRequest req);

    Map<String, Object> commerceUpdate(CommerceRequest req);

    String commerceProductInfo();

    Map<String, Object> getSpiritShops(HttpServletRequest request);

    Map<String, Object> purchaseSpiritShopItem(PurchaseSpiritShopItemRequest req);

    Map<String, Object> purchaseEventBuff(PurchaseEventBuffRequest req);

    Map<String, Object> purchaseGenericShopItem(PurchaseGenericShopItemRequest req);

    Map<String, Object> purchaseUnlock(PurchaseUnlockRequest req);

    Map<String, Object> getGenericShopItemTrackingInfo(GenericShopTrackingRequest req);

    Map<String, Object> purchaseDye(PurchaseDyeRequest req);
}
