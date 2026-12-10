package com.laserver.api.controller;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.shop.CommerceRequest;
import com.laserver.api.dto.shop.GenericShopTrackingRequest;
import com.laserver.api.dto.shop.PurchaseDyeRequest;
import com.laserver.api.dto.shop.PurchaseEventBuffRequest;
import com.laserver.api.dto.shop.PurchaseGenericShopItemRequest;
import com.laserver.api.dto.shop.PurchaseSpiritShopItemRequest;
import com.laserver.api.dto.shop.PurchaseUnlockRequest;
import com.laserver.api.dto.shop.RedeemBoxRequest;
import com.laserver.api.service.AccountShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "商店与兑换", description = "常规商店、先祖兑换树、宝箱、通用商店、内购与染色购买接口")
@RestController
@RequiredArgsConstructor
public class AccountShopController {

    private final AccountShopService accountShopService;

    @Operation(summary = "获取常规商店列表")
    @PostMapping("/account/get_shop")
    public ResponseEntity<Map<String, Object>> getShop(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountShopService.getShop(req));
    }

    @Operation(summary = "获取未开启宝箱列表")
    @PostMapping("/account/lootboxes/get")
    public ResponseEntity<Map<String, Object>> getLootboxes(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountShopService.getLootboxes(req));
    }

    @Operation(summary = "开启魔法宝箱")
    @PostMapping("/account/lootboxes/redeem_box")
    public ResponseEntity<Map<String, Object>> redeemBox(
            @RequestBody(required = false) RedeemBoxRequest req) {
        return ResponseEntity.ok(accountShopService.redeemBox(req));
    }

    @Operation(summary = "获取通用商店定义")
    @PostMapping("/account/get_generic_shops")
    public ResponseEntity<Map<String, Object>> getGenericShops() {
        return ResponseEntity.ok(accountShopService.getGenericShops());
    }

    @Operation(summary = "获取内购商品列表")
    @PostMapping(value = "/account/iaplist", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> iapList() {
        return ResponseEntity.ok(accountShopService.iapList());
    }

    @Operation(summary = "校验内购凭据并发货")
    @PostMapping("/account/commerce/receipt")
    public ResponseEntity<Map<String, Object>> commerceReceipt(
            @RequestBody(required = false) CommerceRequest req) {
        return ResponseEntity.ok(accountShopService.commerceReceipt(req));
    }

    @Operation(summary = "确认内购订单已发货")
    @PostMapping("/account/commerce/fulfill")
    public ResponseEntity<Map<String, Object>> commerceFulfill(
            @RequestBody(required = false) CommerceRequest req) {
        return ResponseEntity.ok(accountShopService.commerceFulfill(req));
    }

    @Operation(summary = "更新内购受赠方信息")
    @PostMapping("/account/commerce/update")
    public ResponseEntity<Map<String, Object>> commerceUpdate(
            @RequestBody(required = false) CommerceRequest req) {
        return ResponseEntity.ok(accountShopService.commerceUpdate(req));
    }

    @Operation(summary = "获取内购商品详情")
    @RequestMapping(path = "/account/commerce/product_info", method = {RequestMethod.POST, RequestMethod.GET},
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> commerceProductInfo() {
        return ResponseEntity.ok(accountShopService.commerceProductInfo());
    }

    @Operation(summary = "获取先祖兑换树")
    @PostMapping("/account/get_spirit_shops")
    public ResponseEntity<Map<String, Object>> getSpiritShops(HttpServletRequest request) {
        return ResponseEntity.ok(accountShopService.getSpiritShops(request));
    }

    @Operation(summary = "购买先祖兑换树物品")
    @PostMapping("/account/purchase_spirit_shop_item")
    public ResponseEntity<Map<String, Object>> purchaseSpiritShopItem(
            @RequestBody(required = false) PurchaseSpiritShopItemRequest req) {
        return ResponseEntity.ok(accountShopService.purchaseSpiritShopItem(req));
    }

    @Operation(summary = "购买活动 Buff")
    @PostMapping("/account/purchase_event_buff")
    public ResponseEntity<Map<String, Object>> purchaseEventBuff(
            @RequestBody(required = false) PurchaseEventBuffRequest req) {
        return ResponseEntity.ok(accountShopService.purchaseEventBuff(req));
    }

    @Operation(summary = "购买通用商店物品")
    @PostMapping("/account/purchase_generic_shop_item")
    public ResponseEntity<Map<String, Object>> purchaseGenericShopItem(
            @RequestBody(required = false) PurchaseGenericShopItemRequest req) {
        return ResponseEntity.ok(accountShopService.purchaseGenericShopItem(req));
    }

    @Operation(summary = "购买解锁物品")
    @PostMapping("/account/purchase_unlock")
    public ResponseEntity<Map<String, Object>> purchaseUnlock(
            @RequestBody(required = false) PurchaseUnlockRequest req) {
        return ResponseEntity.ok(accountShopService.purchaseUnlock(req));
    }

    @Operation(summary = "获取通用商店购买追踪信息")
    @PostMapping("/account/get_generic_shop_item_tracking_info")
    public ResponseEntity<Map<String, Object>> getGenericShopItemTrackingInfo(
            @RequestBody(required = false) GenericShopTrackingRequest req) {
        return ResponseEntity.ok(accountShopService.getGenericShopItemTrackingInfo(req));
    }

    @Operation(summary = "购买物品染色")
    @PostMapping("/account/purchase_dye")
    public ResponseEntity<Map<String, Object>> purchaseDye(
            @RequestBody(required = false) PurchaseDyeRequest req) {
        return ResponseEntity.ok(accountShopService.purchaseDye(req));
    }
}
