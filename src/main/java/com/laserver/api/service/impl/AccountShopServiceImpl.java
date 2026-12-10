package com.laserver.api.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.shop.CommerceRequest;
import com.laserver.api.dto.shop.GenericShopTrackingRequest;
import com.laserver.api.dto.shop.PurchaseDyeRequest;
import com.laserver.api.dto.shop.PurchaseEventBuffRequest;
import com.laserver.api.dto.shop.PurchaseGenericShopItemRequest;
import com.laserver.api.dto.shop.PurchaseSpiritShopItemRequest;
import com.laserver.api.dto.shop.PurchaseUnlockRequest;
import com.laserver.api.dto.shop.RedeemBoxRequest;
import com.laserver.api.dto.shop.ShopItemVo;
import com.laserver.api.exception.ApiException;
import com.laserver.api.converter.ShopItemConverter;
import com.laserver.api.pojo.ColorDyeCurrency;
import com.laserver.api.pojo.ConsumableDef;
import com.laserver.api.pojo.ItemDye;
import com.laserver.api.pojo.Lootbox;
import com.laserver.api.pojo.ShopItem;
import com.laserver.api.pojo.UnlockItem;
import com.laserver.api.pojo.User;
import com.laserver.api.pojo.UserBuff;
import com.laserver.api.pojo.UserConsumable;
import com.laserver.api.pojo.UserCurrency;
import com.laserver.api.service.AccountShopService;
import com.laserver.api.service.ColorDyeCurrencyService;
import com.laserver.api.service.ConsumableDefService;
import com.laserver.api.service.ItemDyeService;
import com.laserver.api.service.LootboxService;
import com.laserver.api.service.ShopItemService;
import com.laserver.api.service.UnlockItemService;
import com.laserver.api.service.UserBuffService;
import com.laserver.api.service.UserConsumableService;
import com.laserver.api.service.UserCurrencyService;
import com.laserver.api.service.UserService;
import com.laserver.api.util.ConfigFileReader;
import com.laserver.api.util.LegacyClientCompat;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 商店与兑换模块服务实现（迁移自 LaServer_PY get_shop/lootboxes/commerce/spirit_shops/purchase_* 等）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountShopServiceImpl implements AccountShopService {

    private static final long DEFAULT_TRACKING_TTL = 1645257L;
    private static final Set<String> DYE_COLORS = Set.of(
            "white", "black", "red", "blue", "cyan", "yellow", "green", "magenta"
    );

    private static final Map<String, String> CURRENCY_COLUMN_ALIAS = Map.ofEntries(
            Map.entry("heart", "heart"),
            Map.entry("hearts", "heart"),
            Map.entry("candle", "candles"),
            Map.entry("candles", "candles"),
            Map.entry("prestige", "prestige"),
            Map.entry("season_candle", "season_candle"),
            Map.entry("season_candles", "season_candle"),
            Map.entry("season_heart", "season_heart"),
            Map.entry("season_hearts", "season_heart"),
            Map.entry("pass_token", "season_pass_token"),
            Map.entry("season_pass_token", "season_pass_token"),
            Map.entry("wax", "wax")
    );

    private final UserService userService;
    private final ShopItemService shopItemService;
    private final ShopItemConverter shopItemConverter;
    private final LootboxService lootboxService;
    private final UserCurrencyService userCurrencyService;
    private final UnlockItemService unlockItemService;
    private final UserConsumableService userConsumableService;
    private final ConsumableDefService consumableDefService;
    private final UserBuffService userBuffService;
    private final ItemDyeService itemDyeService;
    private final ColorDyeCurrencyService colorDyeCurrencyService;
    private final ConfigFileReader configFileReader;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getShop(UserSessionRequest req) {
        requireStrictSession(req);
        if (shopItemService.count() == 0) {
            seedDefaultShopItems();
        }
        List<ShopItemVo> items = shopItemService.lambdaQuery()
                .eq(ShopItem::getListed, true)
                .list()
                .stream()
                .map(shopItemConverter::toVo)
                .toList();
        return Map.of("shop_items", items);
    }

    @Override
    public Map<String, Object> getLootboxes(UserSessionRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        if (StrUtil.isNotBlank(userId) && StrUtil.isNotBlank(session)) {
            if (userService.findByIdAndSession(userId, session) == null) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session or user not found");
            }
        }
        return Map.of("get_lootboxes", listOpenBoxes(userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> redeemBox(RedeemBoxRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        String boxId = req != null ? req.resolveBoxId() : null;
        if (StrUtil.isBlank(userId) || StrUtil.isBlank(session) || StrUtil.isBlank(boxId)) {
            return redeemBoxError("Invalid request body");
        }
        if (userService.findByIdAndSession(userId, session) == null) {
            return redeemBoxError("Invalid session or user not found");
        }

        UserCurrency cur = userCurrencyService.ensureUserCurrency(userId);
        Map<String, Object> node = findSpiritShopNode(boxId);
        long cost = node != null ? parseLong(node.get("cst"), 1L) : 1L;
        String ctyp = node != null ? StrUtil.blankToDefault(StrUtil.toStringOrNull(node.get("ctyp")), "candles") : "candles";
        String field = CURRENCY_COLUMN_ALIAS.getOrDefault(ctyp, "candles");
        long have = getCurrencyBalance(cur, field);

        if (have < cost) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("result", "insufficient_funds");
            body.put("currency", userCurrencyService.buildCurrencyMap(cur));
            body.put("get_consumables", listUserConsumables(userId));
            body.put("get_lootboxes", listOpenBoxes(userId));
            return body;
        }

        setCurrencyBalance(cur, field, have - cost);
        userCurrencyService.updateById(cur);

        long consumableId = pickBoxConsumableId(boxId);
        if (consumableId > 0L) {
            giveConsumable(userId, consumableId, 1L);
        }

        Lootbox box = lootboxService.lambdaQuery()
                .eq(Lootbox::getUserId, userId)
                .eq(Lootbox::getLootboxId, boxId)
                .eq(Lootbox::getOpened, false)
                .one();
        if (box != null) {
            long qty = Math.max((box.getQuantity() != null ? box.getQuantity() : 0L) - 1L, 0L);
            box.setQuantity(qty);
            if (qty <= 0L) {
                box.setOpened(true);
            }
            lootboxService.updateById(box);
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("currency", userCurrencyService.buildCurrencyMap(cur));
        body.put("get_consumables", listUserConsumables(userId));
        body.put("get_lootboxes", listOpenBoxes(userId));
        body.put("result", "ok");
        return body;
    }

    @Override
    public Map<String, Object> getGenericShops() {
        List<Map<String, Object>> defs = loadJsonArrayField("generic_shops.json", "generic_shop_defs");
        return Map.of("generic_shop_defs", defs);
    }

    @Override
    public String iapList() {
        String raw = configFileReader.readRawString("iaplist.json");
        return raw != null ? raw : "{\"iaplist\":[]}";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> commerceReceipt(CommerceRequest req) {
        User me = validateCommerceSession(req);
        String targetUid = CommerceRequest.pickFirst(req.getTargetUid(), req.getTargetUser());
        User target = StrUtil.isNotBlank(targetUid) ? userService.getById(targetUid) : null;
        String receiver = target != null ? target.getId() : me.getId();

        List<Map<String, Object>> txs = extractTransactions(req);
        Map<String, Map<String, Object>> productMap = loadIapProductMap();
        List<Map<String, Object>> out = new ArrayList<>();
        List<Map<String, Object>> grantedAll = new ArrayList<>();

        for (Map<String, Object> tx : txs) {
            String pid = CommerceRequest.pickFromMap(tx, "product_id", "productId", "id");
            if (StrUtil.isBlank(pid)) {
                continue;
            }
            String tid = StrUtil.blankToDefault(
                    CommerceRequest.pickFromMap(tx, "transaction_id", "transactionId", "tid"),
                    IdUtil.randomUUID()
            );
            Map<String, Object> product = productMap.get(pid);
            List<Map<String, Object>> granted = product != null ? grantIapProduct(receiver, product) : List.of();
            grantedAll.addAll(granted);

            Map<String, Object> txRes = new LinkedHashMap<>();
            txRes.put("product_id", pid);
            txRes.put("transaction_id", tid);
            txRes.put("result", "ok");
            txRes.put("status", "verified");
            txRes.put("duplicate", false);
            txRes.put("granted", granted);
            out.add(txRes);
        }

        UserCurrency cur = userCurrencyService.ensureUserCurrency(receiver);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("errorcode", 0);
        body.put("result", "ok");
        body.put("status", "ok");
        body.put("transactions", out);
        body.put("verified", out);
        body.put("granted", grantedAll);
        body.put("currency", userCurrencyService.buildCurrencyMap(cur));
        return body;
    }

    @Override
    public Map<String, Object> commerceFulfill(CommerceRequest req) {
        User me = validateCommerceSession(req);
        String tid = StrUtil.nullToEmpty(CommerceRequest.pickFirst(
                req.getTargetTid(), req.getTransactionId(), req.getTid()));
        String pid = StrUtil.nullToEmpty(req.getProductId());
        UserCurrency cur = userCurrencyService.ensureUserCurrency(me.getId());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("errorcode", 0);
        body.put("result", "ok");
        body.put("status", "fulfilled");
        body.put("transaction_id", tid);
        body.put("product_id", pid);
        body.put("fulfilled", true);
        body.put("currency", userCurrencyService.buildCurrencyMap(cur));
        return body;
    }

    @Override
    public Map<String, Object> commerceUpdate(CommerceRequest req) {
        String gifter = req != null ? StrUtil.nullToEmpty(CommerceRequest.pickFirst(req.getGifter(), req.getUser())) : "";
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("errorcode", 0);
        body.put("result", "ok");
        body.put("status", "ok");
        body.put("gifter", gifter);
        return body;
    }

    @Override
    public String commerceProductInfo() {
        String raw = configFileReader.readRawString("commerce_product_info.json");
        return raw != null ? raw : "{\"products\":[],\"iaplist\":[]}";
    }

    @Override
    public Map<String, Object> getSpiritShops(HttpServletRequest request) {
        cn.hutool.json.JSONObject lib = loadSpiritShopLibrary();
        List<Map<String, Object>> nodes;
        long version = 0L;
        if (lib != null && lib.getJSONArray("spirit_shops") != null) {
            cn.hutool.json.JSONArray arr = lib.getJSONArray("spirit_shops");
            nodes = new ArrayList<>(arr.size());
            for (int i = 0; i < arr.size(); i++) {
                cn.hutool.json.JSONObject item = arr.getJSONObject(i);
                if (item != null) {
                    nodes.add(item);
                }
            }
            version = lib.getLong("spirit_shops_version", 0L);
        } else {
            nodes = loadJsonArrayField("spirit_shops.json", "spirit_shops");
        }
        int[] ver = LegacyClientCompat.parseUaVersion(request.getHeader("User-Agent"));
        int maxNodes = resolveSpiritTreeLimit(ver);
        if (maxNodes > 0 && nodes.size() > maxNodes) {
            nodes = limitSpiritTreeByAncestor(nodes, maxNodes);
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("spirit_shops", nodes);
        body.put("spirit_shops_total_count", nodes.size());
        body.put("spirit_shops_version", version);
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> purchaseSpiritShopItem(PurchaseSpiritShopItemRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        String itemName = req != null ? req.getItemName() : null;
        if (StrUtil.isBlank(userId) || StrUtil.isBlank(session) || StrUtil.isBlank(itemName)) {
            return spiritPurchaseError("Missing required fields", userId, null);
        }
        if (userService.findByIdAndSession(userId, session) == null) {
            return spiritPurchaseError("Invalid session or user not found", userId, null);
        }

        UserCurrency cur = userCurrencyService.ensureUserCurrency(userId);
        ShopItem shopItem = req.getUnlockId() != null
                ? shopItemService.lambdaQuery().eq(ShopItem::getUnlockid, req.getUnlockId()).one()
                : null;
        Map<String, Object> treeNode = findSpiritShopNode(itemName);

        String currencyType = "candles";
        long cost = 0L;
        if (shopItem != null) {
            currencyType = StrUtil.blankToDefault(shopItem.getCurrencyType(), "candles");
            cost = shopItem.getUnlockCost() != null ? shopItem.getUnlockCost() : 0L;
        } else if (treeNode != null) {
            String nodeCur = StrUtil.blankToDefault(StrUtil.toStringOrNull(treeNode.get("ctyp")), "candles");
            long nodeCost = parseLong(treeNode.get("cst"), 0L);
            String mappedCol = CURRENCY_COLUMN_ALIAS.get(nodeCur);
            if (nodeCost > 0L && mappedCol != null) {
                currencyType = mappedCol;
                cost = nodeCost;
            }
        }

        long balance = getCurrencyBalance(cur, currencyType);
        if (cost > 0L && balance < cost) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("result", "error");
            body.put("code", "INSUFFICIENT_CURRENCY");
            body.put("error", "Insufficient " + currencyType);
            body.put("currency_type", currencyType);
            body.put("required", cost);
            body.put("available", balance);
            body.put("currency", userCurrencyService.buildCurrencyMap(cur));
            body.put("update_unlocks", List.of());
            body.put("get_lootboxes", listOpenBoxes(userId));
            return body;
        }
        setCurrencyBalance(cur, currencyType, balance - cost);

        boolean isLootbox = (treeNode != null && "lootbox".equals(String.valueOf(treeNode.get("typ"))))
                || itemName.startsWith("lootbox");
        long now = System.currentTimeMillis() / 1000L;

        if (isLootbox) {
            String ltype = treeNode != null ? StrUtil.blankToDefault(StrUtil.toStringOrNull(treeNode.get("typ")), "lootbox") : "lootbox";
            Lootbox box = lootboxService.lambdaQuery()
                    .eq(Lootbox::getUserId, userId)
                    .eq(Lootbox::getLootboxId, itemName)
                    .eq(Lootbox::getOpened, false)
                    .one();
            if (box != null) {
                box.setQuantity((box.getQuantity() != null ? box.getQuantity() : 0L) + 1L);
                lootboxService.updateById(box);
            } else {
                box = new Lootbox();
                box.setUserId(userId);
                box.setLootboxId(itemName);
                box.setLootboxType(ltype);
                box.setQuantity(1L);
                box.setAcquiredAt(now);
                box.setOpened(false);
                lootboxService.save(box);
            }

            List<Map<String, Object>> updateUnlocks = new ArrayList<>();
            UnlockItem existingUnlock = unlockItemService.lambdaQuery()
                    .eq(UnlockItem::getUserId, userId)
                    .eq(UnlockItem::getName, itemName)
                    .one();
            if (existingUnlock == null) {
                saveUnlockItem(userId, itemName, "spiritshop", false, now);
                updateUnlocks.add(unlockEntry("spiritshop", itemName, 0L, false));
            } else if (!Boolean.TRUE.equals(existingUnlock.getAck())) {
                updateUnlocks.add(unlockEntry("spiritshop", itemName, 0L, false));
            }
            userCurrencyService.updateById(cur);
            return spiritPurchaseOk(userId, cur, updateUnlocks);
        }

        UnlockItem existing = unlockItemService.lambdaQuery()
                .eq(UnlockItem::getUserId, userId)
                .eq(UnlockItem::getName, itemName)
                .one();
        if (existing != null) {
            setCurrencyBalance(cur, currencyType, balance);
            List<Map<String, Object>> updateUnlocks = !Boolean.TRUE.equals(existing.getAck())
                    ? List.of(unlockEntry("spiritshop", itemName, 0L, false))
                    : List.of();
            return spiritPurchaseOk(userId, cur, updateUnlocks);
        }

        saveUnlockItem(userId, itemName, "spiritshop", false, now);
        List<Map<String, Object>> updateUnlocks = new ArrayList<>();
        updateUnlocks.add(unlockEntry("spiritshop", itemName, 0L, false));

        if (treeNode != null) {
            String typ = String.valueOf(treeNode.get("typ"));
            if ("heart".equals(typ)) {
                setCurrencyBalance(cur, "heart", getCurrencyBalance(cur, "heart") + 1L);
            } else if ("season_heart".equals(typ)) {
                setCurrencyBalance(cur, "season_heart", getCurrencyBalance(cur, "season_heart") + 1L);
            }
        }

        cur.setUpdatedAt(LocalDateTime.now());
        userCurrencyService.updateById(cur);
        return spiritPurchaseOk(userId, cur, updateUnlocks);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> purchaseEventBuff(PurchaseEventBuffRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        if (StrUtil.isBlank(userId) || StrUtil.isBlank(session)
                || userService.findByIdAndSession(userId, session) == null) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("result", "error");
            body.put("update_buffs", List.of());
            body.put("get_buffs", List.of());
            body.put("get_buffs_sign", "");
            body.put("error", "Invalid session or user not found");
            return body;
        }

        String buffId = firstNonBlank(req.getBuffId(), req.getEventBuffId(), req.getBuffName(), req.getItemName(), req.getName());
        if (StrUtil.isNotBlank(buffId)) {
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            UserBuff buff = new UserBuff();
            buff.setUserId(userId);
            buff.setBuffId(buffId);
            buff.setBuffType("event");
            buff.setValue(1.0);
            buff.setDuration(600L);
            buff.setCreatedAt(now);
            buff.setExpiresAt(now.plusMinutes(10));
            userBuffService.save(buff);
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "ok");
        body.put("update_buffs", List.of());
        body.put("get_buffs", loadActiveBuffMaps(userId));
        body.put("get_buffs_sign", "");
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> purchaseGenericShopItem(PurchaseGenericShopItemRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        if (StrUtil.isBlank(userId) || StrUtil.isBlank(session)
                || userService.findByIdAndSession(userId, session) == null) {
            return genericShopFailed("Invalid session or user not found", null, List.of());
        }

        Map<String, Object> def = findGenericShopDef(req);
        String itemType = def != null ? StrUtil.nullToEmpty(StrUtil.toStringOrNull(def.get("item_type"))) : "";
        String itemName = def != null && def.get("item_name") != null
                ? String.valueOf(def.get("item_name"))
                : req.getItemName();
        long itemCount = def != null ? Math.max(1L, parseLong(def.get("item_count"), 1L)) : 1L;
        long cost = def != null ? parseLong(def.get("cost"), 0L) : 0L;
        String currencyType = def != null && def.get("currency_type") != null
                ? CURRENCY_COLUMN_ALIAS.getOrDefault(String.valueOf(def.get("currency_type")), "candles")
                : "candles";

        UserCurrency cur = userCurrencyService.ensureUserCurrency(userId);
        if (cost > 0L) {
            long have = getCurrencyBalance(cur, currencyType);
            if (have < cost) {
                Map<String, Object> body = genericShopFailed("INSUFFICIENT_CURRENCY", cur, listUserConsumables(userId));
                body.put("code", "INSUFFICIENT_CURRENCY");
                body.put("currency_type", currencyType);
                body.put("required", cost);
                body.put("available", have);
                return body;
            }
            setCurrencyBalance(cur, currencyType, have - cost);
            cur.setUpdatedAt(LocalDateTime.now());
            userCurrencyService.updateById(cur);
        }

        if ("consumable".equals(itemType)) {
            Long cid = resolveConsumableId(req.getConsumableId(), itemName, req.getConsumableName());
            if (cid != null) {
                giveConsumable(userId, cid, itemCount);
            }
        }

        long trackingId = def != null ? parseLong(def.get("id"), 0L) : (req.getId() != null ? req.getId() : 0L);
        List<Map<String, Object>> tracking = new ArrayList<>();
        if (trackingId > 0L) {
            tracking.add(Map.of("count", 1, "id", trackingId, "ttl", resolveDailyTtl()));
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("generic_shop_purchase", "success");
        body.put("generic_shop_item_tracking_info", tracking);
        body.put("get_consumables", listUserConsumables(userId));
        body.put("currency", userCurrencyService.buildCurrencyMap(cur));
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> purchaseUnlock(PurchaseUnlockRequest req) {
        if (req == null || req.getUser() == null || req.getSession() == null || req.getCost() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("result", "missing_parameters"));
        }
        User user = userService.findByIdAndSession(req.getUser(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, Map.of("result", "unauthorized"));
        }

        UserCurrency cur = userCurrencyService.ensureUserCurrency(user.getId());
        Set<String> owned = unlockItemService.lambdaQuery()
                .eq(UnlockItem::getUserId, user.getId())
                .list()
                .stream()
                .map(UnlockItem::getName)
                .collect(Collectors.toSet());

        if (StrUtil.isNotBlank(req.getName()) && StrUtil.isNotBlank(req.getType()) && req.getAck() != null) {
            if (owned.contains(req.getName())) {
                return Map.of("result", "already");
            }
            long have = cur.getCandles() != null ? cur.getCandles() : 0L;
            if (have < req.getCost()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("result", "insufficient_currency"));
            }
            cur.setCandles(have - req.getCost());
            userCurrencyService.updateById(cur);

            long now = System.currentTimeMillis() / 1000L;
            saveUnlockItem(user.getId(), req.getName(), req.getType(), req.getAck(), now);
            List<Map<String, Object>> updates = new ArrayList<>();
            updates.add(unlockEntry(req.getType(), req.getName(), now, req.getAck()));

            if ("cape".equals(req.getName()) && !owned.contains("GainedFlame")) {
                saveUnlockItem(user.getId(), "GainedFlame", "level", false, now);
                updates.add(unlockEntry("level", "GainedFlame", now, false));
            }
            if ("SkyHubFirstArrival".equals(req.getName()) && !owned.contains("HubStatueForm")) {
                saveUnlockItem(user.getId(), "HubStatueForm", "level", false, now);
                updates.add(unlockEntry("level", "HubStatueForm", now, false));
            }

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("result", "ok");
            body.put("currency", userCurrencyService.buildCurrencyMap(cur));
            body.put("update_unlocks", updates);
            return body;
        }

        if (req.getUnlockId() != null) {
            ShopItem item = shopItemService.lambdaQuery().eq(ShopItem::getUnlockid, req.getUnlockId()).one();
            if (item == null) {
                throw new ApiException(HttpStatus.NOT_FOUND, Map.of("result", "item_not_found"));
            }
            if (owned.contains(item.getName())) {
                return Map.of("result", "already");
            }
            String col = CURRENCY_COLUMN_ALIAS.getOrDefault(
                    StrUtil.blankToDefault(item.getCurrencyType(), "candles"), "candles");
            long cost = item.getUnlockCost() != null ? item.getUnlockCost() : 0L;
            long have = getCurrencyBalance(cur, col);
            if (have < cost) {
                throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("result", "insufficient_currency"));
            }
            setCurrencyBalance(cur, col, have - cost);
            userCurrencyService.updateById(cur);

            long now = System.currentTimeMillis() / 1000L;
            saveUnlockItem(user.getId(), item.getName(), "shop", false, now);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("result", "ok");
            body.put("currency", userCurrencyService.buildCurrencyMap(cur));
            body.put("update_unlocks", List.of(unlockEntry("shop", item.getName(), now, false)));
            return body;
        }

        throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("result", "invalid_request"));
    }

    @Override
    public Map<String, Object> getGenericShopItemTrackingInfo(GenericShopTrackingRequest req) {
        requireStrictSession(req);
        String shopName = req.getShopName();
        List<Map<String, Object>> info = new ArrayList<>();
        for (Map<String, Object> shop : loadJsonArrayField("generic_shops.json", "generic_shop_defs")) {
            String name = StrUtil.blankToDefault(
                    StrUtil.toStringOrNull(shop.get("name")),
                    StrUtil.toStringOrNull(shop.get("shop_name"))
            );
            if (StrUtil.isNotBlank(shopName) && !shopName.equals(name)) {
                continue;
            }
            Object rawItems = shop.get("items");
            if (!(rawItems instanceof List<?> items)) {
                continue;
            }
            for (Object obj : items) {
                if (!(obj instanceof Map<?, ?> it)) {
                    continue;
                }
                Object iidObj = it.get("id") != null ? it.get("id")
                        : (it.get("unlockid") != null ? it.get("unlockid") : it.get("item_id"));
                long iid = parseLong(iidObj, 0L);
                if (iid <= 0L) {
                    continue;
                }
                Map<String, Object> entry = new LinkedHashMap<>();
                entry.put("id", iid);
                entry.put("count", parseLong(it.get("count"), 1L));
                entry.put("ttl", parseLong(it.get("ttl"), DEFAULT_TRACKING_TTL));
                info.add(entry);
            }
        }
        return Map.of("generic_shop_item_tracking_info", info);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> purchaseDye(PurchaseDyeRequest req) {
        User user = requireStrictSession(req);
        if (StrUtil.isBlank(req.getUnlockName())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing unlock_name");
        }
        String upgradeDye = "(" + joinDyeSlot(req.getPrimarySlot()) + "," + joinDyeSlot(req.getSecondarySlot()) + ")";
        long now = System.currentTimeMillis() / 1000L;

        UnlockItem item = unlockItemService.lambdaQuery()
                .eq(UnlockItem::getUserId, user.getId())
                .eq(UnlockItem::getName, req.getUnlockName())
                .one();
        if (item == null) {
            item = saveUnlockItem(user.getId(), req.getUnlockName(), "spiritshop", true, now);
        }

        ItemDye dye = itemDyeService.getByKey(user.getId(), req.getUnlockName());
        if (dye == null) {
            dye = new ItemDye();
            dye.setUserId(user.getId());
            dye.setUnlockName(req.getUnlockName());
            dye.setUpgradeDye(upgradeDye);
            dye.setCreatedAt(now);
            dye.setUpdatedAt(now);
            itemDyeService.save(dye);
        } else {
            dye.setUpgradeDye(upgradeDye);
            dye.setUpdatedAt(now);
            itemDyeService.updateByKey(dye);
        }

        ensureColorDyeRows(user.getId(), req.getPrimarySlot(), req.getSecondarySlot());
        UserCurrency cur = userCurrencyService.ensureUserCurrency(user.getId());

        Map<String, Object> itemMap = new LinkedHashMap<>();
        itemMap.put("upgrades", Map.of("types", List.of(), "dyes", List.of(), "count", 0));
        itemMap.put("type", item.getUnlockType());
        itemMap.put("name", item.getName());
        itemMap.put("created_at", item.getCreatedAt());
        itemMap.put("ack", Boolean.TRUE.equals(item.getAck()));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("purchase_result", List.of("success", "undefined", List.of(itemMap)));
        body.put("currency", buildColorCurrencyMap(cur));
        return body;
    }

    // ==================== 内部辅助方法 ====================

    private User requireStrictSession(UserSessionRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        if (StrUtil.isBlank(userId) || StrUtil.isBlank(session)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        User user = userService.findByIdAndSession(userId, session);
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session or user not found");
        }
        return user;
    }

    private User validateCommerceSession(CommerceRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        User user = (StrUtil.isNotBlank(userId) && StrUtil.isNotBlank(session))
                ? userService.findByIdAndSession(userId, session)
                : null;
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, Map.of("errorcode", 1, "result", "invalid_session"));
        }
        return user;
    }

    private List<Map<String, Object>> listOpenBoxes(String userId) {
        if (StrUtil.isBlank(userId)) {
            return List.of();
        }
        long now = System.currentTimeMillis() / 1000L;
        return lootboxService.lambdaQuery()
                .eq(Lootbox::getUserId, userId)
                .eq(Lootbox::getOpened, false)
                .list()
                .stream()
                .filter(lb -> lb.getExpiresAt() == null || lb.getExpiresAt() >= now)
                .map(lb -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("lootbox_id", lb.getLootboxId());
                    map.put("type", StrUtil.blankToDefault(lb.getLootboxType(), "lootbox"));
                    map.put("quantity", lb.getQuantity() != null ? lb.getQuantity() : 0L);
                    map.put("acquired_at", lb.getAcquiredAt() != null ? lb.getAcquiredAt() : 0L);
                    return map;
                })
                .toList();
    }

    private List<Map<String, Object>> listUserConsumables(String userId) {
        return userConsumableService.lambdaQuery()
                .eq(UserConsumable::getUserId, userId)
                .list()
                .stream()
                .filter(c -> c.getQuantity() == null || c.getQuantity() > 0L)
                .map(c -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("consumable_id", c.getConsumableId());
                    map.put("cooldown_until", c.getCooldownUntil() != null ? c.getCooldownUntil() : 0L);
                    map.put("quantity", c.getQuantity() != null ? c.getQuantity() : 0L);
                    return map;
                })
                .toList();
    }

    private void giveConsumable(String userId, long consumableId, long count) {
        UserConsumable existing = userConsumableService.lambdaQuery()
                .eq(UserConsumable::getUserId, userId)
                .eq(UserConsumable::getConsumableId, consumableId)
                .one();
        if (existing != null) {
            existing.setQuantity((existing.getQuantity() != null ? existing.getQuantity() : 0L) + count);
            existing.setUpdatedAt(LocalDateTime.now());
            userConsumableService.updateById(existing);
        } else {
            UserConsumable item = new UserConsumable();
            item.setUserId(userId);
            item.setConsumableId(consumableId);
            item.setCooldownUntil(0L);
            item.setQuantity(count);
            item.setCreatedAt(LocalDateTime.now());
            item.setUpdatedAt(LocalDateTime.now());
            userConsumableService.save(item);
        }
    }

    private long pickBoxConsumableId(String boxId) {
        List<ConsumableDef> defs = consumableDefService.list();
        if (defs.isEmpty()) {
            return 0L;
        }
        int idx = Math.abs(boxId.hashCode()) % defs.size();
        Long cid = defs.get(idx).getConsumableId();
        return cid != null ? cid : 0L;
    }

    private Long resolveConsumableId(Object idObj, String... names) {
        if (idObj != null) {
            long parsed = parseLong(idObj, -1L);
            if (parsed >= 0L) {
                return parsed;
            }
        }
        for (String name : names) {
            if (StrUtil.isNotBlank(name)) {
                ConsumableDef def = consumableDefService.lambdaQuery().eq(ConsumableDef::getName, name).one();
                if (def != null) {
                    return def.getConsumableId();
                }
            }
        }
        return null;
    }

    private Map<String, Object> redeemBoxError(String error) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "error");
        body.put("error", error);
        body.put("currency", Map.of());
        body.put("get_consumables", List.of());
        body.put("get_lootboxes", List.of());
        return body;
    }

    private Map<String, Object> spiritPurchaseError(String error, String userId, UserCurrency cur) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "error");
        body.put("error", error);
        body.put("currency", cur != null ? userCurrencyService.buildCurrencyMap(cur) : Map.of());
        body.put("update_unlocks", List.of());
        body.put("get_lootboxes", listOpenBoxes(userId));
        return body;
    }

    private Map<String, Object> spiritPurchaseOk(String userId, UserCurrency cur, List<Map<String, Object>> updateUnlocks) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "ok");
        body.put("currency", userCurrencyService.buildCurrencyMap(cur));
        body.put("update_unlocks", updateUnlocks);
        body.put("get_lootboxes", listOpenBoxes(userId));
        return body;
    }

    private Map<String, Object> genericShopFailed(String error, UserCurrency cur, List<Map<String, Object>> consumables) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("generic_shop_purchase", "failed");
        body.put("error", error);
        body.put("generic_shop_item_tracking_info", List.of());
        body.put("get_consumables", consumables);
        body.put("currency", cur != null ? userCurrencyService.buildCurrencyMap(cur) : Map.of());
        return body;
    }

    private UnlockItem saveUnlockItem(String userId, String name, String type, boolean ack, long now) {
        UnlockItem unlock = new UnlockItem();
        unlock.setUserId(userId);
        unlock.setName(name);
        unlock.setUnlockType(type);
        unlock.setAck(ack);
        unlock.setCreatedAt(now);
        unlockItemService.save(unlock);
        return unlock;
    }

    private Map<String, Object> unlockEntry(String type, String name, long createdAt, boolean ack) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("type", type);
        entry.put("name", name);
        entry.put("created_at", createdAt);
        entry.put("ack", ack);
        return entry;
    }

    private Map<String, Object> findSpiritShopNode(String itemName) {
        if (StrUtil.isBlank(itemName)) {
            return null;
        }
        for (Map<String, Object> node : loadJsonArrayField("spirit_shops.json", "spirit_shops")) {
            if (itemName.equals(node.get("nm"))) {
                return node;
            }
        }
        return null;
    }

    private Map<String, Object> findGenericShopDef(PurchaseGenericShopItemRequest req) {
        List<Map<String, Object>> defs = loadJsonArrayField("generic_shops.json", "generic_shop_defs");
        for (Map<String, Object> d : defs) {
            long id = parseLong(d.get("id"), 0L);
            if (id > 0L && (id == parseLong(req.getId(), 0L) || id == parseLong(req.getItemId(), 0L)
                    || id == parseLong(req.getShopItemId(), 0L) || id == parseLong(req.getGenericShopItemId(), 0L)
                    || id == parseLong(req.getUnlockId(), 0L))) {
                return d;
            }
        }
        String name = firstNonBlank(req.getName(), req.getShopItemName(), req.getDefName());
        if (StrUtil.isNotBlank(name)) {
            for (Map<String, Object> d : defs) {
                if (name.equals(d.get("name"))) {
                    return d;
                }
            }
        }
        String itemName = firstNonBlank(req.getItemName(), req.getConsumableName());
        if (StrUtil.isNotBlank(itemName)) {
            for (Map<String, Object> d : defs) {
                if (itemName.equals(d.get("item_name"))) {
                    return d;
                }
            }
        }
        return null;
    }

    private int resolveSpiritTreeLimit(int[] ver) {
        if (ver == null) {
            return 0;
        }
        if (ver[0] > 0 || ver[1] >= 26) {
            return 0;
        }
        if (ver[1] >= 20) {
            return 500;
        }
        if (ver[1] >= 10) {
            return 250;
        }
        return 120;
    }

    private cn.hutool.json.JSONObject loadSpiritShopLibrary() {
        java.io.File staticFile = new java.io.File("/app/static_responses/account__get_spirit_shops.json");
        if (!staticFile.isFile()) {
            java.io.File cfg = configFileReader.resolveFile("spirit_shops.json");
            if (cfg != null && cfg.getParentFile() != null && cfg.getParentFile().getParentFile() != null) {
                staticFile = new java.io.File(cfg.getParentFile().getParentFile(),
                        "resources/static_responses/account__get_spirit_shops.json");
            }
        }
        if (staticFile.isFile()) {
            try {
                return cn.hutool.json.JSONUtil.readJSONObject(staticFile, java.nio.charset.StandardCharsets.UTF_8);
            } catch (Exception ex) {
                log.warn("读取静态先祖兑换树失败: {}", ex.getMessage());
            }
        }
        return null;
    }

    private List<Map<String, Object>> limitSpiritTreeByAncestor(List<Map<String, Object>> nodes, int maxNodes) {
        Map<Long, Map<String, Object>> byId = new LinkedHashMap<>();
        List<Long> rootOrder = new ArrayList<>();
        for (Map<String, Object> n : nodes) {
            long id = parseLong(n.get("id"), 0L);
            if (id != 0L) {
                byId.put(id, n);
            }
            if (parseLong(n.get("dep"), 0L) == 0L && id != 0L) {
                rootOrder.add(id);
            }
        }
        Map<Long, List<Map<String, Object>>> trees = new LinkedHashMap<>();
        for (Long rid : rootOrder) {
            trees.put(rid, new ArrayList<>());
        }
        for (Map<String, Object> n : nodes) {
            long curId = parseLong(n.get("id"), 0L);
            long rootId = 0L;
            int guard = 0;
            Map<String, Object> cur = n;
            while (cur != null && guard++ < 64) {
                long dep = parseLong(cur.get("dep"), 0L);
                if (dep == 0L) {
                    rootId = parseLong(cur.get("id"), 0L);
                    break;
                }
                cur = byId.get(dep);
            }
            if (rootId != 0L && trees.containsKey(rootId)) {
                trees.get(rootId).add(n);
            } else if (curId != 0L && trees.containsKey(curId)) {
                trees.get(curId).add(n);
            }
        }
        List<Map<String, Object>> out = new ArrayList<>(maxNodes);
        for (Long rid : rootOrder) {
            List<Map<String, Object>> tree = trees.get(rid);
            if (tree == null || tree.isEmpty()) {
                continue;
            }
            if (!out.isEmpty() && out.size() + tree.size() > maxNodes) {
                break;
            }
            out.addAll(tree);
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> extractTransactions(CommerceRequest req) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (req.getTransactions() instanceof List<?> rawList) {
            for (Object o : rawList) {
                if (o instanceof Map<?, ?> m) {
                    list.add((Map<String, Object>) m);
                }
            }
        } else if (req.getTransactions() instanceof Map<?, ?> m) {
            list.add((Map<String, Object>) m);
        }
        if (list.isEmpty()) {
            String pid = CommerceRequest.pickFirst(req.getTargetPid(), req.getTargetProductId(), req.getProductId());
            if (StrUtil.isNotBlank(pid)) {
                String tid = StrUtil.blankToDefault(
                        CommerceRequest.pickFirst(req.getReceipt(), req.getTransactionId()), pid);
                list.add(Map.of("product_id", pid, "transaction_id", tid));
            }
        }
        return list;
    }

    private Map<String, Map<String, Object>> loadIapProductMap() {
        Map<String, Map<String, Object>> map = new LinkedHashMap<>();
        for (Map<String, Object> p : loadJsonArrayField("iaplist.json", "iaplist")) {
            String id = StrUtil.toStringOrNull(p.get("id"));
            if (StrUtil.isNotBlank(id)) {
                map.put(id, p);
            }
        }
        return map;
    }

    private List<Map<String, Object>> grantIapProduct(String userId, Map<String, Object> product) {
        List<Map<String, Object>> granted = new ArrayList<>();
        UserCurrency cur = userCurrencyService.ensureUserCurrency(userId);
        grantCurrencyPair(cur, product.get("currencyType"), product.get("currencyCount"), granted);
        grantCurrencyPair(cur, product.get("currencyType2"), product.get("currencyCount2"), granted);

        String pid = StrUtil.nullToEmpty(StrUtil.toStringOrNull(product.get("id")));
        if (pid.toUpperCase().startsWith("SPASS")) {
            cur.setVip(1L);
            granted.add(Map.of("currency", "vip", "count", 1, "total", 1));
        }
        cur.setUpdatedAt(LocalDateTime.now());
        userCurrencyService.updateById(cur);

        if (product.get("unlocks") instanceof List<?> unlocks) {
            Set<String> owned = unlockItemService.lambdaQuery()
                    .eq(UnlockItem::getUserId, userId)
                    .list()
                    .stream()
                    .map(UnlockItem::getName)
                    .collect(Collectors.toSet());
            long now = System.currentTimeMillis() / 1000L;
            for (Object u : unlocks) {
                if (!(u instanceof String unl) || StrUtil.isBlank(unl)) {
                    continue;
                }
                if (unl.startsWith("{{")) {
                    granted.add(Map.of("unlock", unl));
                } else if (owned.contains(unl)) {
                    granted.add(Map.of("unlock", unl, "already_owned", true));
                } else {
                    saveUnlockItem(userId, unl, "spiritshop", false, now);
                    owned.add(unl);
                    granted.add(Map.of("unlock", unl));
                }
            }
        }
        return granted;
    }

    private void grantCurrencyPair(UserCurrency cur, Object typeObj, Object countObj, List<Map<String, Object>> granted) {
        String ctype = StrUtil.toStringOrNull(typeObj);
        long count = parseLong(countObj, 0L);
        if (StrUtil.isBlank(ctype) || count <= 0L) {
            return;
        }
        String col = CURRENCY_COLUMN_ALIAS.get(ctype);
        if (col == null) {
            return;
        }
        long total = getCurrencyBalance(cur, col) + count;
        setCurrencyBalance(cur, col, total);
        granted.add(Map.of("currency", ctype, "count", count, "total", total));
    }

    private List<Map<String, Object>> loadActiveBuffMaps(String userId) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        return userBuffService.lambdaQuery()
                .eq(UserBuff::getUserId, userId)
                .list()
                .stream()
                .filter(b -> b.getExpiresAt() == null || b.getExpiresAt().isAfter(now))
                .map(b -> {
                    long activeUntil = b.getExpiresAt() != null
                            ? b.getExpiresAt().toEpochSecond(ZoneOffset.UTC)
                            : (System.currentTimeMillis() / 1000L + 600L);
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("active_until", activeUntil);
                    map.put("buff_id", parseLong(b.getBuffId(), 0L));
                    map.put("cooldown_until", 0L);
                    map.put("giver_user_id", userId);
                    return map;
                })
                .toList();
    }

    private String joinDyeSlot(List<String> slot) {
        if (slot == null || slot.isEmpty()) {
            return "none";
        }
        List<String> parts = slot.stream().filter(StrUtil::isNotBlank).toList();
        return parts.isEmpty() ? "none" : String.join("_", parts);
    }

    private void ensureColorDyeRows(String userId, List<String> primary, List<String> secondary) {
        Set<String> colors = new LinkedHashSet<>();
        collectColors(primary, colors);
        collectColors(secondary, colors);
        for (String color : colors) {
            String colorCol = "color_" + color;
            if (colorDyeCurrencyService.getByKey(userId, colorCol) == null) {
                ColorDyeCurrency row = new ColorDyeCurrency();
                row.setUserId(userId);
                row.setColorName(colorCol);
                row.setValue(0L);
                colorDyeCurrencyService.save(row);
            }
        }
    }

    private void collectColors(List<String> slot, Set<String> out) {
        if (slot == null) {
            return;
        }
        for (String dye : slot) {
            if (StrUtil.isBlank(dye)) {
                continue;
            }
            String c = dye.split("_")[0];
            if (DYE_COLORS.contains(c)) {
                out.add(c);
            }
        }
    }

    private Map<String, Object> buildColorCurrencyMap(UserCurrency cur) {
        Map<String, Object> map = new LinkedHashMap<>(userCurrencyService.buildCurrencyMap(cur));
        for (String c : DYE_COLORS) {
            map.putIfAbsent("color_" + c, 0L);
        }
        if (cur != null) {
            for (ColorDyeCurrency row : colorDyeCurrencyService.listByUserId(cur.getUserId())) {
                map.put(row.getColorName(), row.getValue() != null ? row.getValue() : 0L);
            }
        }
        return map;
    }

    private long getCurrencyBalance(UserCurrency cur, String field) {
        Long val = switch (field) {
            case "candles" -> cur.getCandles();
            case "heart" -> cur.getHeart();
            case "heart_wax" -> cur.getHeartWax();
            case "prestige" -> cur.getPrestige();
            case "prestige_vip" -> cur.getPrestigeVip();
            case "prestige_wax" -> cur.getPrestigeWax();
            case "season_candle" -> cur.getSeasonCandle();
            case "season_wax" -> cur.getSeasonWax();
            case "season_wax_14" -> cur.getSeasonWax14();
            case "season_heart" -> cur.getSeasonHeart();
            case "season_pass_token" -> cur.getSeasonPassToken();
            case "vip" -> cur.getVip();
            case "wax" -> cur.getWax();
            default -> 0L;
        };
        return val != null ? val : 0L;
    }

    private void setCurrencyBalance(UserCurrency cur, String field, long value) {
        switch (field) {
            case "candles" -> cur.setCandles(value);
            case "heart" -> cur.setHeart(value);
            case "heart_wax" -> cur.setHeartWax(value);
            case "prestige" -> cur.setPrestige(value);
            case "prestige_vip" -> cur.setPrestigeVip(value);
            case "prestige_wax" -> cur.setPrestigeWax(value);
            case "season_candle" -> cur.setSeasonCandle(value);
            case "season_wax" -> cur.setSeasonWax(value);
            case "season_wax_14" -> cur.setSeasonWax14(value);
            case "season_heart" -> cur.setSeasonHeart(value);
            case "season_pass_token" -> cur.setSeasonPassToken(value);
            case "vip" -> cur.setVip(value);
            case "wax" -> cur.setWax(value);
            default -> log.warn("未知货币列: {}", field);
        }
    }

    private long resolveDailyTtl() {
        long now = System.currentTimeMillis() / 1000L;
        return Math.max(86400L - (now % 86400L), 1L);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> loadJsonArrayField(String filename, String fieldName) {
        JSONObject obj = configFileReader.readJsonObject(filename);
        if (obj == null) {
            return List.of();
        }
        JSONArray arr = obj.getJSONArray(fieldName);
        if (arr == null) {
            return List.of();
        }
        List<Map<String, Object>> result = new ArrayList<>(arr.size());
        for (int i = 0; i < arr.size(); i++) {
            JSONObject entry = arr.getJSONObject(i);
            if (entry != null) {
                result.add(new LinkedHashMap<>((Map<String, Object>) (Map<?, ?>) entry));
            }
        }
        return result;
    }

    private void seedDefaultShopItems() {
        List<ShopItem> defaults = List.of(
                shopItem("dayhub_body", 3691343236L, 0L),
                shopItem("dayhub_hair", 1229053584L, 0L),
                shopItem("dayhub_mask", 3663390882L, 0L),
                shopItem("dayhub_wing", 2245279351L, 0L),
                shopItem("home_prop", 2035109393L, 0L)
        );
        shopItemService.saveBatch(defaults);
    }

    private ShopItem shopItem(String name, long unlockid, long cost) {
        ShopItem item = new ShopItem();
        item.setName(name);
        item.setUnlockid(unlockid);
        item.setUnlockCost(cost);
        item.setCurrencyType("heart");
        item.setListed(true);
        item.setUnlockDep(0L);
        item.setVisualDep(0L);
        item.setX(0L);
        item.setY(0L);
        return item;
    }

    private String firstNonBlank(Object... candidates) {
        for (Object c : candidates) {
            if (c != null) {
                String s = String.valueOf(c).trim();
                if (!s.isEmpty()) {
                    return s;
                }
            }
        }
        return null;
    }

    private long parseLong(Object val, long defaultVal) {
        if (val == null) {
            return defaultVal;
        }
        if (val instanceof Number num) {
            return num.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(val).trim());
        } catch (NumberFormatException ex) {
            return defaultVal;
        }
    }
}
