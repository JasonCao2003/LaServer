package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.inventory.BuffRemoveRequest;
import com.laserver.api.dto.inventory.CollectCollectibleRequest;
import com.laserver.api.dto.inventory.CollectPickupBatchRequest;
import com.laserver.api.dto.inventory.ConsumeItemRequest;
import com.laserver.api.dto.inventory.LevelPickupsRequest;
import com.laserver.api.dto.inventory.RemoteOutfitRequest;
import com.laserver.api.dto.inventory.SetCheckpointRequest;
import com.laserver.api.dto.inventory.SetOutfitRequest;
import com.laserver.api.dto.inventory.UnlockAckRequest;
import com.laserver.api.dto.inventory.WingBuffDepositRequest;
import com.laserver.api.dto.inventory.WingBuffNamesRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.converter.ForgeRateConverter;
import com.laserver.api.pojo.Collectible;
import com.laserver.api.pojo.ConsumableDef;
import com.laserver.api.pojo.ForgeRate;
import com.laserver.api.pojo.ItemDye;
import com.laserver.api.pojo.LevelPickup;
import com.laserver.api.pojo.UnlockItem;
import com.laserver.api.pojo.User;
import com.laserver.api.pojo.UserBuff;
import com.laserver.api.pojo.UserCheckpoint;
import com.laserver.api.pojo.UserConsumable;
import com.laserver.api.pojo.UserCurrency;
import com.laserver.api.pojo.UserOutfit;
import com.laserver.api.pojo.UserPickup;
import com.laserver.api.pojo.UserWingBuff;
import com.laserver.api.service.AccountInventoryService;
import com.laserver.api.service.CollectibleService;
import com.laserver.api.service.ConsumableDefService;
import com.laserver.api.service.ForgeRateService;
import com.laserver.api.service.ItemDyeService;
import com.laserver.api.service.LevelPickupService;
import com.laserver.api.service.UnlockItemService;
import com.laserver.api.service.UserBuffService;
import com.laserver.api.service.UserCheckpointService;
import com.laserver.api.service.UserConsumableService;
import com.laserver.api.service.UserCurrencyService;
import com.laserver.api.service.UserOutfitService;
import com.laserver.api.service.UserPickupService;
import com.laserver.api.service.UserService;
import com.laserver.api.service.UserWingBuffService;
import com.laserver.api.util.ConfigFileReader;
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
 * 物品与装扮库存服务实现（迁移自 LaServer_PY 消耗品/魔法/Buff/光翼/动作/解锁/神坛/装扮/拾取接口）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountInventoryServiceImpl implements AccountInventoryService {

    private final UserService userService;
    private final ConsumableDefService consumableDefService;
    private final UserConsumableService userConsumableService;
    private final UserBuffService userBuffService;
    private final UserWingBuffService userWingBuffService;
    private final CollectibleService collectibleService;
    private final UnlockItemService unlockItemService;
    private final ItemDyeService itemDyeService;
    private final UserCheckpointService userCheckpointService;
    private final UserOutfitService userOutfitService;
    private final LevelPickupService levelPickupService;
    private final UserPickupService userPickupService;
    private final UserCurrencyService userCurrencyService;
    private final ForgeRateService forgeRateService;
    private final ForgeRateConverter forgeRateConverter;
    private final ConfigFileReader configFileReader;
    private final com.fasterxml.jackson.databind.ObjectMapper json;

    // ==================== 消耗品与魔法 ====================

    @Override
    public Map<String, Object> getConsumableDefs() {
        List<Map<String, Object>> defs = loadJsonArrayField("consumable_defs.json", "get_consumable_defs");
        if (defs.isEmpty()) {
            defs = consumableDefService.list().stream().map(this::toConsumableDefMap).toList();
        }
        return Map.of("get_consumable_defs", defs);
    }

    @Override
    public Map<String, Object> getConsumables(UserSessionRequest req) {
        return getConsumablesInternal(req);
    }

    @Override
    public Map<String, Object> getConsumables1(UserSessionRequest req) {
        return getConsumablesInternal(req);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> consumeItem1(ConsumeItemRequest req) {
        User user = requireStrictSession(req);
        Long consumableId = resolveConsumableId(req);
        int count = req.getConsumableCount() != null && req.getConsumableCount() > 0 ? req.getConsumableCount() : 1;

        String status = "failed";
        List<Map<String, Object>> updatedConsumables = List.of();
        if (consumableId != null) {
            UserConsumable item = userConsumableService.lambdaQuery()
                    .eq(UserConsumable::getUserId, user.getId())
                    .eq(UserConsumable::getConsumableId, consumableId)
                    .one();
            long now = System.currentTimeMillis() / 1000L;
            long qty = item != null && item.getQuantity() != null ? item.getQuantity() : 0L;
            long cooldown = item != null && item.getCooldownUntil() != null ? item.getCooldownUntil() : 0L;
            if (item != null && qty >= count && cooldown <= now) {
                ConsumableDef def = consumableDefService.lambdaQuery()
                        .eq(ConsumableDef::getConsumableId, consumableId)
                        .one();
                long cdMinutes = def != null && def.getCooldown() != null ? def.getCooldown().longValue() : 0L;
                long newCd = cdMinutes > 0 ? now + cdMinutes * 60L : 0L;
                item.setQuantity(qty - count);
                item.setCooldownUntil(newCd);
                item.setUpdatedAt(LocalDateTime.now());
                userConsumableService.updateById(item);

                if (def != null && def.getBuffId() != null && def.getBuffId() > 0L) {
                    long durationMin = 10L;
                    UserBuff buff = new UserBuff();
                    buff.setUserId(user.getId());
                    buff.setBuffId(String.valueOf(def.getBuffId()));
                    buff.setBuffType("consumable");
                    buff.setValue(1.0);
                    buff.setDuration(durationMin * 60L);
                    LocalDateTime nowDt = LocalDateTime.now(ZoneOffset.UTC);
                    buff.setCreatedAt(nowDt);
                    buff.setExpiresAt(nowDt.plusMinutes(durationMin));
                    userBuffService.save(buff);
                }

                status = "success";
                updatedConsumables = List.of(toUserConsumableMap(item));
            }
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("consume_item", status);
        body.put("get_buffs", loadActiveBuffMaps(user.getId()));
        body.put("get_buffs_sign", "");
        body.put("get_consumables", updatedConsumables);
        body.put("shared_results", List.of());
        body.put("new_height", 1.0);
        return body;
    }

    // ==================== Buff ====================

    @Override
    public Map<String, Object> getBuffDefs() {
        List<Map<String, Object>> defs = loadJsonArrayField("buff_defs.json", "get_buff_defs");
        return Map.of("get_buff_defs", defs);
    }

    @Override
    public Map<String, Object> getBuffs(UserSessionRequest req) {
        String userId = requireLenientUser(req);
        return buildBuffsResponse(userId);
    }

    @Override
    public Map<String, Object> getBuffs1(UserSessionRequest req) {
        User user = requireStrictSession(req);
        return buildBuffsResponse(user.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> removeBuff1(BuffRemoveRequest req) {
        User user = requireStrictSession(req);
        String identifier = firstNonBlank(req.getBuffId(), req.getId(), req.getBuffName());
        if (StrUtil.isNotBlank(identifier)) {
            userBuffService.lambdaUpdate()
                    .eq(UserBuff::getUserId, user.getId())
                    .eq(UserBuff::getBuffId, identifier)
                    .remove();
        }
        Map<String, Object> body = new LinkedHashMap<>(buildBuffsResponse(user.getId()));
        body.put("remove_buff", "success");
        return body;
    }

    // ==================== 光翼 ====================

    @Override
    public Map<String, Object> getWingBuffs(UserSessionRequest req) {
        User user = requireStrictSession(req);
        Map<String, Map<String, Object>> merged = new LinkedHashMap<>();
        if (shouldAutoFullUnlock(user.getCreatedAt())) {
            for (Map<String, Object> wb : loadWingBuffsFromConfig()) {
                String nm = StrUtil.toStringOrNull(wb.get("name"));
                if (StrUtil.isNotBlank(nm)) {
                    merged.put(nm, wb);
                }
            }
        }
        for (UserWingBuff wb : userWingBuffService.lambdaQuery().eq(UserWingBuff::getUserId, user.getId()).list()) {
            merged.put(wb.getName(), toWingBuffMap(wb));
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "ok");
        body.put("wing_buffs", new ArrayList<>(merged.values()));
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> wingBuffsCollect(WingBuffNamesRequest req) {
        User user = requireStrictSession(req);
        List<String> names = resolveNames(req);
        List<Map<String, Object>> updates = new ArrayList<>();
        for (String name : names) {
            UserWingBuff wb = userWingBuffService.lambdaQuery()
                    .eq(UserWingBuff::getUserId, user.getId())
                    .eq(UserWingBuff::getName, name)
                    .one();
            if (wb != null) {
                wb.setCollected(true);
                userWingBuffService.updateById(wb);
            } else {
                wb = new UserWingBuff();
                wb.setUserId(user.getId());
                wb.setName(name);
                wb.setCollected(true);
                wb.setDeposited(false);
                wb.setLastConversion(0L);
                wb.setDepositId(0L);
                userWingBuffService.save(wb);
            }
            updates.add(Map.of("collected", true, "name", name));
        }
        return Map.of("result", "ok", "update_wing_buffs", updates);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> wingBuffsDrop(WingBuffNamesRequest req) {
        User user = requireStrictSession(req);
        List<String> names = resolveNames(req);
        List<Map<String, Object>> updates = new ArrayList<>();
        for (String name : names) {
            UserWingBuff wb = userWingBuffService.lambdaQuery()
                    .eq(UserWingBuff::getUserId, user.getId())
                    .eq(UserWingBuff::getName, name)
                    .one();
            if (wb != null) {
                wb.setCollected(false);
                userWingBuffService.updateById(wb);
            }
            updates.add(Map.of("collected", false, "name", name));
        }
        return Map.of("result", "ok", "update_wing_buffs", updates);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> wingBuffsDeposit(WingBuffDepositRequest req) {
        User user = requireStrictSession(req);
        if (req.getNameDepositIdPairs() == null || req.getNameDepositIdPairs().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "no pairs");
        }
        List<Map<String, Object>> updates = new ArrayList<>();
        for (List<Object> pair : req.getNameDepositIdPairs()) {
            if (pair == null || pair.size() < 2) {
                continue;
            }
            String name = String.valueOf(pair.get(0));
            long depId = parseLong(pair.get(1), 0L);
            UserWingBuff wb = userWingBuffService.lambdaQuery()
                    .eq(UserWingBuff::getUserId, user.getId())
                    .eq(UserWingBuff::getName, name)
                    .one();
            if (wb != null) {
                wb.setDeposited(true);
                wb.setDepositId(depId);
                wb.setCollected(false);
                userWingBuffService.updateById(wb);
            } else {
                wb = new UserWingBuff();
                wb.setUserId(user.getId());
                wb.setName(name);
                wb.setCollected(false);
                wb.setDeposited(true);
                wb.setDepositId(depId);
                wb.setLastConversion(0L);
                userWingBuffService.save(wb);
            }
            Map<String, Object> u = new LinkedHashMap<>();
            u.put("collected", false);
            u.put("deposit_id", depId);
            u.put("deposited", true);
            u.put("name", name);
            updates.add(u);
        }
        return Map.of("result", "ok", "update_wing_buffs", updates);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> wingBuffsConvert(UserSessionRequest req) {
        User user = requireStrictSession(req);
        seedWingBuffsIfEmpty(user.getId());
        long now = System.currentTimeMillis() / 1000L;

        UserCurrency currency = userCurrencyService.ensureUserCurrency(user.getId());
        List<UserWingBuff> all = userWingBuffService.lambdaQuery()
                .eq(UserWingBuff::getUserId, user.getId())
                .list();
        int converted = 0;
        for (UserWingBuff wb : all) {
            if (Boolean.TRUE.equals(wb.getDeposited())) {
                continue;
            }
            currency.setPrestige((currency.getPrestige() != null ? currency.getPrestige() : 0L) + 1L);
            wb.setDeposited(true);
            wb.setLastConversion(now);
            userWingBuffService.updateById(wb);
            converted++;
        }
        currency.setUpdatedAt(LocalDateTime.now());
        userCurrencyService.updateById(currency);

        List<Map<String, Object>> wingBuffsList = all.stream().map(this::toWingBuffMap).toList();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "ok");
        body.put("currency", userCurrencyService.buildCurrencyMap(currency));
        body.put("wing_buffs", wingBuffsList);
        body.put("converted", converted);
        return body;
    }

    // ==================== 动作与解锁 ====================

    @Override
    public Map<String, Object> getCollectibles(UserSessionRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        if (StrUtil.isBlank(userId) || StrUtil.isBlank(session)) {
            return Map.of("collectibles", loadJsonArrayField("collectibles.json", "collectibles"));
        }
        User user = userService.findByIdAndSession(userId, session);
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "invalid session");
        }

        Map<String, Map<String, Object>> merged = new LinkedHashMap<>();
        if (shouldAutoFullUnlock(user.getCreatedAt())) {
            for (Map<String, Object> c : loadJsonArrayField("quandongzuo.json", "collectibles")) {
                String id = StrUtil.toStringOrNull(c.get("id"));
                if (StrUtil.isNotBlank(id)) {
                    merged.put(id, c);
                }
            }
        }
        for (Map<String, Object> c : loadJsonArrayField("collectibles.json", "collectibles")) {
            String id = StrUtil.toStringOrNull(c.get("id"));
            if (StrUtil.isNotBlank(id)) {
                merged.putIfAbsent(id, c);
            }
        }
        for (Collectible row : collectibleService.lambdaQuery().eq(Collectible::getUserId, userId).list()) {
            merged.put(row.getId(), toCollectibleMap(row));
        }
        return Map.of("collectibles", new ArrayList<>(merged.values()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> collectCollectible(CollectCollectibleRequest req) {
        User user = requireStrictSession(req);
        List<Collectible> existingList = collectibleService.lambdaQuery()
                .eq(Collectible::getUserId, user.getId())
                .list();
        Map<String, Collectible> existing = existingList.stream()
                .collect(Collectors.toMap(Collectible::getId, c -> c, (a, b) -> a, LinkedHashMap::new));

        if (existing.isEmpty()) {
            for (Map<String, Object> dc : loadJsonArrayField("collectibles.json", "collectibles")) {
                String cid = StrUtil.toStringOrNull(dc.get("id"));
                if (StrUtil.isBlank(cid)) {
                    continue;
                }
                Collectible c = new Collectible();
                c.setUserId(user.getId());
                c.setId(cid);
                c.setUsed(Boolean.TRUE.equals(dc.get("used")));
                c.setCandleSpace(Boolean.TRUE.equals(dc.get("candle_space")));
                c.setCarrying(Boolean.TRUE.equals(dc.get("carrying")));
                c.setLevel(parseLong(dc.get("level"), 0L));
                c.setPermanentLevel(parseLong(dc.get("permanent_level"), 0L));
                collectibleService.save(c);
                existing.put(cid, c);
            }
        }

        if (StrUtil.isNotBlank(req.getName())) {
            String name = req.getName();
            boolean carrying = Boolean.TRUE.equals(req.getCarrying());
            Collectible c = existing.get(name);
            if (c == null) {
                c = new Collectible();
                c.setUserId(user.getId());
                c.setId(name);
                c.setUsed(false);
                c.setCandleSpace(false);
                c.setCarrying(carrying);
                c.setLevel(1L);
                c.setPermanentLevel(1L);
                collectibleService.save(c);
                existing.put(name, c);
            } else {
                c.setLevel((c.getLevel() != null ? c.getLevel() : 0L) + 1L);
                if (c.getPermanentLevel() == null || c.getPermanentLevel() < 1L) {
                    c.setPermanentLevel(1L);
                }
                c.setCarrying(carrying);
                collectibleService.updateById(c);
            }
        }

        List<Map<String, Object>> result = existing.values().stream()
                .map(this::toCollectibleMap)
                .toList();
        return Map.of("collectibles", result);
    }

    @Override
    public Map<String, Object> ackCollectible() {
        return Map.of();
    }

    @Override
    public Map<String, Object> getUnlocks(UserSessionRequest req) {
        User user = requireStrictSession(req);
        Map<String, Map<String, Object>> merged = new LinkedHashMap<>();

        if (shouldAutoFullUnlock(user.getCreatedAt())) {
            for (Map<String, Object> item : loadJsonArrayField("quandongzuo.json", "unlocks")) {
                putUnlockIfNamed(merged, item);
            }
            for (Map<String, Object> item : loadJsonArrayField("kaiquantu.json", "unlocks")) {
                putUnlockIfNamed(merged, item);
            }
        }
        for (Map<String, Object> item : loadJsonArrayField("default_unlocks.json", "unlocks")) {
            putUnlockIfNamed(merged, item);
        }

        Map<String, String> dyeMap = itemDyeService.listByUserId(user.getId())
                .stream()
                .filter(d -> StrUtil.isNotBlank(d.getUnlockName()) && StrUtil.isNotBlank(d.getUpgradeDye()))
                .collect(Collectors.toMap(ItemDye::getUnlockName, ItemDye::getUpgradeDye, (a, b) -> b));

        for (UnlockItem row : unlockItemService.lambdaQuery().eq(UnlockItem::getUserId, user.getId()).list()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", row.getName());
            item.put("type", StrUtil.blankToDefault(row.getUnlockType(), "spiritshop"));
            item.put("ack", Boolean.TRUE.equals(row.getAck()));
            item.put("created_at", row.getCreatedAt() != null ? row.getCreatedAt() : 0L);
            if (dyeMap.containsKey(row.getName())) {
                item.put("upgrade_dye", dyeMap.get(row.getName()));
            }
            merged.put(row.getName(), item);
        }

        List<Map<String, Object>> items = new ArrayList<>(merged.values());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("unlocks", items);
        body.put("unlocks_total_count", items.size());
        var limits = configFileReader.readJsonObject("unlock_limits.json");
        int budget = limits == null ? 142952 : limits.getInt("legacy_max_bytes", 142952);
        try {
            if (json.writeValueAsBytes(body).length > budget) {
                items.sort(java.util.Comparator.comparingInt(AccountInventoryServiceImpl::unlockPriority));
                int used = 64; // Covers envelope and count even for a ten-digit item count.
                int keep = 0;
                for (var item : items) {
                    used += json.writeValueAsBytes(item).length + 1;
                    if (used > budget) break;
                    keep++;
                }
                items.subList(keep, items.size()).clear();
                body.put("unlocks_total_count", keep);
            }
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalStateException("无法序列化解锁列表", e);
        }
        return body;
    }

    private static int unlockPriority(Map<String, Object> item) {
        String name = String.valueOf(item.get("name"));
        if (name.startsWith("emote_upgrade_")) return 0;
        if (name.contains("_Wing_") || name.contains("_Cape") || name.endsWith("Wing")) return 1;
        if (name.startsWith("CharSkyKid_")) return 2;
        if (name.startsWith("Char") || name.startsWith("NPC_") || name.startsWith("Nest_")) return 4;
        return "level".equals(item.get("type")) ? 5 : 3;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> ackUnlock(UnlockAckRequest req) {
        if (req == null || StrUtil.isBlank(req.getUser()) || StrUtil.isBlank(req.getSession())) {
            return Map.of("result", "Missing required parameters: user, session, name");
        }
        if (userService.findByIdAndSession(req.getUser(), req.getSession()) == null) {
            return Map.of("result", "unauthorized");
        }
        String name = StrUtil.trim(req.getName());
        if (StrUtil.isBlank(name)) {
            return Map.of("result", "missing_parameters: name");
        }

        UnlockItem unlock = unlockItemService.lambdaQuery()
                .eq(UnlockItem::getUserId, req.getUser())
                .eq(UnlockItem::getName, name)
                .one();
        if (unlock == null) {
            unlock = new UnlockItem();
            unlock.setUserId(req.getUser());
            unlock.setName(name);
            unlock.setUnlockType("spiritshop");
            unlock.setAck(true);
            unlock.setCreatedAt(System.currentTimeMillis() / 1000L);
            unlockItemService.save(unlock);
        } else {
            unlock.setAck(true);
            unlockItemService.updateById(unlock);
        }

        Map<String, Object> item = new LinkedHashMap<>();
        item.put("type", StrUtil.blankToDefault(unlock.getUnlockType(), "spiritshop"));
        item.put("name", unlock.getName());
        item.put("created_at", unlock.getCreatedAt() != null ? unlock.getCreatedAt() : 0L);
        item.put("ack", true);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", true);
        body.put("update_unlocks", List.of(item));
        return body;
    }

    // ==================== 神坛检查点 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getCheckpoints(UserSessionRequest req) {
        User user = requireStrictSession(req);
        UserCheckpoint cp = userCheckpointService.lambdaQuery()
                .eq(UserCheckpoint::getUserId, user.getId())
                .one();
        if (cp == null) {
            cp = new UserCheckpoint();
            cp.setUserId(user.getId());
            cp.setCheckpoints("[]");
            userCheckpointService.save(cp);
            return Map.of("checkpoints", List.of());
        }
        return Map.of("checkpoints", parseJsonArray(cp.getCheckpoints()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> setCheckpoint(SetCheckpointRequest req) {
        if (req == null || req.getUser() == null || req.getSession() == null
                || req.getLevelId() == null || req.getLevelHash() == null
                || req.getBstId() == null || req.getStates() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Missing required parameters: user, session, level_id, level_hash, bst_id, states");
        }
        User user = requireStrictSession(req);
        UserCheckpoint cpEntity = userCheckpointService.lambdaQuery()
                .eq(UserCheckpoint::getUserId, user.getId())
                .one();
        if (cpEntity == null) {
            cpEntity = new UserCheckpoint();
            cpEntity.setUserId(user.getId());
            cpEntity.setCheckpoints("[]");
            userCheckpointService.save(cpEntity);
        }

        List<Map<String, Object>> checkpoints = new ArrayList<>(parseJsonArray(cpEntity.getCheckpoints()));
        int updatedIdx = -1;
        long furthestArcOrder = -1L;
        for (int i = 0; i < checkpoints.size(); i++) {
            Map<String, Object> item = checkpoints.get(i);
            if (req.getLevelId().equals(item.get("level_id"))) {
                updatedIdx = i;
            }
            long arcOrder = parseLong(item.get("arc_order"), -1L);
            if (arcOrder > furthestArcOrder) {
                furthestArcOrder = arcOrder;
            }
        }

        if (updatedIdx != -1) {
            Map<String, Object> existing = new LinkedHashMap<>(checkpoints.remove(updatedIdx));
            existing.put("user", user.getId());
            existing.put("level_hash", req.getLevelHash());
            existing.put("bst_id", req.getBstId());
            existing.put("states", req.getStates());
            checkpoints.add(0, existing);
        } else {
            long arcOrder = lookupCheckpointArcOrder(req.getLevelId());
            boolean isFurthest = false;
            if (arcOrder > furthestArcOrder) {
                for (Map<String, Object> item : checkpoints) {
                    item.put("is_furthest", false);
                }
                isFurthest = true;
            }
            Map<String, Object> created = new LinkedHashMap<>();
            created.put("user", user.getId());
            created.put("level_id", req.getLevelId());
            created.put("level_hash", req.getLevelHash());
            created.put("bst_id", req.getBstId());
            created.put("states", req.getStates());
            created.put("is_furthest", isFurthest);
            created.put("arc_order", arcOrder);
            checkpoints.add(0, created);
        }

        cpEntity.setCheckpoints(JSONUtil.toJsonStr(checkpoints));
        userCheckpointService.updateById(cpEntity);
        return Map.of("checkpoints", checkpoints);
    }

    // ==================== 外观装扮 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getOutfit(UserSessionRequest req) {
        String userId = req != null ? req.getUser() : null;
        User user = StrUtil.isNotBlank(userId) ? userService.getById(userId) : null;
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "User not found");
        }
        UserOutfit outfit = userOutfitService.lambdaQuery()
                .eq(UserOutfit::getUserId, userId)
                .one();
        if (outfit == null) {
            outfit = buildDefaultOutfit(userId);
            userOutfitService.save(outfit);
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "ok");
        body.put("set_outfit", serializeOutfit(outfit));
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> setOutfit(SetOutfitRequest req) {
        if (req == null || StrUtil.isBlank(req.getUser()) || StrUtil.isBlank(req.getSession()) || req.getOutfit() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required fields: user_id, session, or outfit");
        }
        User user = requireStrictSession(req);
        UserOutfit outfit = userOutfitService.lambdaQuery()
                .eq(UserOutfit::getUserId, user.getId())
                .one();
        boolean isNew = outfit == null;
        if (isNew) {
            outfit = buildDefaultOutfit(user.getId());
        }
        applyOutfitPatch(outfit, req.getOutfit());
        if (isNew) {
            userOutfitService.save(outfit);
        } else {
            userOutfitService.updateById(outfit);
        }
        return Map.of("result", "ok", "message", "Outfit updated successfully");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getRemoteOutfit(RemoteOutfitRequest req) {
        User viewer = requireStrictSession(req);
        String target = req.resolveTarget();
        if (StrUtil.isBlank(target)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing target");
        }
        User targetUser = userService.getById(target);
        if (targetUser == null && target.contains(":")) {
            targetUser = userService.getById(target.split(":")[0]);
        }
        UserOutfit outfit;
        if (targetUser != null) {
            outfit = userOutfitService.lambdaQuery().eq(UserOutfit::getUserId, targetUser.getId()).one();
            if (outfit == null) {
                outfit = buildDefaultOutfit(targetUser.getId());
                userOutfitService.save(outfit);
            }
        } else {
            outfit = buildDefaultOutfit(StrUtil.subPre(target, 36));
        }

        log.info("get_remote_outfit viewer={} target={}", viewer.getId(), target);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "ok");
        body.put("get_remote_outfit", serializeOutfit(outfit));
        body.put("serendipity_types", List.of());
        return body;
    }

    // ==================== 关卡拾取与烛火 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getLevelPickups(LevelPickupsRequest req) {
        if (req == null || req.getUser() == null || req.getSession() == null || req.getLevel() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        User user = requireStrictSession(req);
        long levelVal = parseLong(req.getLevel(), 0L);
        List<LevelPickup> pickups = levelPickupService.lambdaQuery()
                .eq(LevelPickup::getUserId, user.getId())
                .eq(LevelPickup::getLevel, levelVal)
                .list();
        if (pickups.isEmpty()) {
            pickups = seedDefaultLevelPickups(user.getId(), levelVal);
        }

        Map<String, Map<String, Object>> emittersMap = new LinkedHashMap<>();
        for (LevelPickup p : pickups) {
            Map<String, Object> emitter = emittersMap.computeIfAbsent(p.getEmitterName(), name -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("emitter_name", name);
                m.put("events", new ArrayList<Map<String, Object>>());
                return m;
            });
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> events = (List<Map<String, Object>>) emitter.get("events");
            Map<String, Object> ev = new LinkedHashMap<>();
            ev.put("preactive_duration", p.getPreactiveDuration());
            ev.put("pool_name", p.getPoolName());
            ev.put("pool_amount", p.getPoolAmount());
            ev.put("last_chunk_seq", p.getLastChunkSeq());
            ev.put("event_name", p.getEventName());
            ev.put("emit_interval", p.getEmitInterval());
            ev.put("currency_type", p.getCurrencyType());
            ev.put("collected", p.getCollected());
            ev.put("chunks_per_emit", p.getChunksPerEmit());
            ev.put("chunk_size_likelihood", parseJsonPrimitiveList(p.getChunkSizeLikelihood(), List.of(1.0, 0.0, 0.0)));
            ev.put("chunk_size_amount", parseJsonPrimitiveList(p.getChunkSizeAmount(), List.of(1, 0, 0)));
            ev.put("active_duration", p.getActiveDuration());
            events.add(ev);
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("level", req.getLevel());
        body.put("pickups", List.of());
        body.put("global_pickups", List.of());
        body.put("pickup_emitters", new ArrayList<>(emittersMap.values()));
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> collectPickupBatch(CollectPickupBatchRequest req) {
        if (req == null || req.getUser() == null || req.getSession() == null
                || req.getLevelId() == null || req.getPickupIds() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    Map.of("result", Map.of("error", "Missing required parameters: user, session, level_id, pickup_ids")));
        }
        User user = userService.findByIdAndSession(req.getUser(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED,
                    Map.of("result", Map.of("error", "Invalid session or user not found")));
        }

        UserCurrency uc = userCurrencyService.lambdaQuery().eq(UserCurrency::getUserId, user.getId()).one();
        if (uc == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, Map.of("result", "not_found"));
        }

        long waxGain = req.getPickupIds().size() * 4L;
        long seasonCandleGain = 0L;
        if (req.getGlobalPickupIds() != null) {
            for (Object gid : req.getGlobalPickupIds()) {
                if (parseLong(gid, -1L) == 4180017154L) {
                    seasonCandleGain += 1L;
                } else {
                    waxGain += 4L;
                }
            }
        }
        uc.setWax((uc.getWax() != null ? uc.getWax() : 0L) + waxGain);
        uc.setSeasonCandle((uc.getSeasonCandle() != null ? uc.getSeasonCandle() : 0L) + seasonCandleGain);
        uc.setUpdatedAt(LocalDateTime.now());
        userCurrencyService.updateById(uc);

        List<ForgeRate> forgeRates = forgeRateService.lambdaQuery().eq(ForgeRate::getUserId, user.getId()).list();
        if (!forgeRates.isEmpty()) {
            forgeRates.get(0).setResetAcknowledged(true);
            forgeRateService.updateById(forgeRates.get(0));
        }

        UserPickup userPickup = userPickupService.lambdaQuery().eq(UserPickup::getUserId, user.getId()).one();
        List<Map<String, Object>> pickupsList = userPickup != null && StrUtil.isNotBlank(userPickup.getPickups())
                ? new ArrayList<>(parseJsonArray(userPickup.getPickups()))
                : new ArrayList<>();
        boolean hasLevel = pickupsList.stream().anyMatch(p -> req.getLevelId().equals(p.get("level")));
        if (!hasLevel) {
            Map<String, Object> levelPickups = new LinkedHashMap<>();
            levelPickups.put("global_pickups", List.of());
            levelPickups.put("pickups", List.of());
            levelPickups.put("level", req.getLevelId());
            levelPickups.put("pickup_emitters", List.of());
            pickupsList.add(levelPickups);
        }
        if (userPickup == null) {
            userPickup = new UserPickup();
            userPickup.setUserId(user.getId());
            userPickup.setPickups(JSONUtil.toJsonStr(pickupsList));
            userPickupService.save(userPickup);
        } else {
            userPickup.setPickups(JSONUtil.toJsonStr(pickupsList));
            userPickupService.updateById(userPickup);
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("currency", userCurrencyService.buildCurrencyMap(uc));
        body.put("level_id", req.getLevelId());
        body.put("update_forge_rates", forgeRates.stream().map(forgeRateConverter::toVo).toList());
        return body;
    }

    // ==================== 内部辅助方法 ====================

    private Map<String, Object> getConsumablesInternal(UserSessionRequest req) {
        String userId = requireLenientUser(req);
        List<Map<String, Object>> items = userConsumableService.lambdaQuery()
                .eq(UserConsumable::getUserId, userId)
                .list()
                .stream()
                .filter(c -> c.getQuantity() == null || c.getQuantity() > 0L)
                .map(this::toUserConsumableMap)
                .toList();
        return Map.of("get_consumables", items);
    }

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

    private String requireLenientUser(UserSessionRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        if (StrUtil.isBlank(userId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        String session = req.getSession();
        if (StrUtil.isNotBlank(session) && userService.findByIdAndSession(userId, session) == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session or user not found");
        }
        return userId;
    }

    private Long resolveConsumableId(ConsumeItemRequest req) {
        if (req.getConsumableId() != null) {
            long parsed = parseLong(req.getConsumableId(), -1L);
            if (parsed >= 0L) {
                return parsed;
            }
        }
        String name = firstNonBlank(req.getConsumableName(), req.getItemName(), req.getName());
        if (StrUtil.isNotBlank(name)) {
            ConsumableDef def = consumableDefService.lambdaQuery().eq(ConsumableDef::getName, name).one();
            if (def != null) {
                return def.getConsumableId();
            }
        }
        return null;
    }

    private Map<String, Object> buildBuffsResponse(String userId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("get_buffs", loadActiveBuffMaps(userId));
        body.put("get_buffs_sign", "");
        return body;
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
                    map.put("buff_id", parseLongOrString(b.getBuffId()));
                    map.put("cooldown_until", 0L);
                    map.put("giver_user_id", userId);
                    return map;
                })
                .toList();
    }

    private Map<String, Object> toConsumableDefMap(ConsumableDef def) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", def.getConsumableId());
        map.put("name", def.getName());
        map.put("buff_id", def.getBuffId());
        map.put("cooldown", def.getCooldown());
        map.put("icon", def.getIcon());
        map.put("event", def.getEvent());
        map.put("is_toy", def.getIsToy());
        map.put("type", def.getType());
        map.put("param", def.getParam());
        return map;
    }

    private Map<String, Object> toUserConsumableMap(UserConsumable uc) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("consumable_id", uc.getConsumableId());
        map.put("cooldown_until", uc.getCooldownUntil() != null ? uc.getCooldownUntil() : 0L);
        map.put("quantity", uc.getQuantity() != null ? uc.getQuantity() : 0L);
        return map;
    }

    private Map<String, Object> toWingBuffMap(UserWingBuff wb) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", wb.getName());
        map.put("collected", Boolean.TRUE.equals(wb.getCollected()));
        map.put("deposited", Boolean.TRUE.equals(wb.getDeposited()));
        map.put("last_conversion", wb.getLastConversion() != null ? wb.getLastConversion() : 0L);
        map.put("deposit_id", wb.getDepositId() != null ? wb.getDepositId() : 0L);
        return map;
    }

    private Map<String, Object> toCollectibleMap(Collectible c) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", c.getId());
        map.put("used", Boolean.TRUE.equals(c.getUsed()));
        map.put("candle_space", Boolean.TRUE.equals(c.getCandleSpace()));
        map.put("carrying", Boolean.TRUE.equals(c.getCarrying()));
        map.put("level", c.getLevel() != null ? c.getLevel() : 0L);
        map.put("permanent_level", c.getPermanentLevel() != null ? c.getPermanentLevel() : 0L);
        return map;
    }

    private void seedWingBuffsIfEmpty(String userId) {
        if (userWingBuffService.lambdaQuery().eq(UserWingBuff::getUserId, userId).exists()) {
            return;
        }
        Set<String> seen = new LinkedHashSet<>();
        for (Map<String, Object> b : loadWingBuffsFromConfig()) {
            String name = StrUtil.toStringOrNull(b.get("name"));
            if (StrUtil.isBlank(name) || !seen.add(name)) {
                continue;
            }
            long dep = parseLong(b.get("deposit_id"), 0L) & 0x7FFFFFFFFFFFFFFFL;
            UserWingBuff wb = new UserWingBuff();
            wb.setUserId(userId);
            wb.setName(name);
            wb.setCollected(true);
            wb.setDeposited(false);
            wb.setLastConversion(0L);
            wb.setDepositId(dep);
            userWingBuffService.save(wb);
        }
    }

    private List<Map<String, Object>> loadWingBuffsFromConfig() {
        List<Map<String, Object>> list = loadJsonArrayField("all_wing_buffs.json", "wing_buffs");
        for (Map<String, Object> b : list) {
            b.putIfAbsent("collected", true);
            b.putIfAbsent("deposited", false);
            b.putIfAbsent("last_conversion", 0L);
            b.putIfAbsent("deposit_id", 0L);
        }
        return list;
    }

    private boolean shouldAutoFullUnlock(Long createdAt) {
        JSONObject cfg = configFileReader.readJsonObject("full_unlock.json");
        if (cfg == null) {
            return false;
        }
        boolean enabled = cfg.getBool("enabled", false);
        long since = cfg.getLong("since", 0L);
        long ts = createdAt != null ? createdAt : 0L;
        return enabled && ts >= since;
    }

    private void putUnlockIfNamed(Map<String, Map<String, Object>> merged, Map<String, Object> item) {
        String name = StrUtil.toStringOrNull(item.get("name"));
        if (StrUtil.isNotBlank(name)) {
            merged.put(name, item);
        }
    }

    private List<String> resolveNames(WingBuffNamesRequest req) {
        if (req.getNames() != null && !req.getNames().isEmpty()) {
            return req.getNames();
        }
        if (StrUtil.isNotBlank(req.getName())) {
            return List.of(req.getName());
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "no names");
    }

    private long lookupCheckpointArcOrder(String levelId) {
        String raw = configFileReader.readRawString("checkpoint_defs.json");
        if (StrUtil.isBlank(raw)) {
            return -1L;
        }
        for (Map<String, Object> def : parseJsonArray(raw)) {
            if (levelId.equals(def.get("level_id"))) {
                return parseLong(def.get("arc_order"), -1L);
            }
        }
        return -1L;
    }

    private UserOutfit buildDefaultOutfit(String userId) {
        UserOutfit o = new UserOutfit();
        o.setUserId(userId);
        o.setWingTex(0L);
        o.setWingPat(0L);
        o.setWingMask(0L);
        o.setWingId(2245279351L);
        o.setVoice(9L);
        o.setSeed(16515L);
        o.setScale(0.22549559);
        o.setRefreshversion(0L);
        o.setPropTex(0L);
        o.setPropPat(0L);
        o.setPropMask(0L);
        o.setPropId(2035109393L);
        o.setNeckTex(0L);
        o.setNeckPat(0L);
        o.setNeckMask(0L);
        o.setNeckId(3800884691L);
        o.setMaskTex(0L);
        o.setMaskPat(0L);
        o.setMaskMask(0L);
        o.setMaskId(3663390882L);
        o.setHornTex(0L);
        o.setHornPat(0L);
        o.setHornMask(0L);
        o.setHornId(3680499229L);
        o.setHeight(1.93536222);
        o.setHatTex(0L);
        o.setHatPat(0L);
        o.setHatMask(0L);
        o.setHatId(1470462579L);
        o.setHairTex(0L);
        o.setHairPat(0L);
        o.setHairMask(0L);
        o.setHairId(1229053584L);
        o.setFeetTex(0L);
        o.setFeetPat(0L);
        o.setFeetMask(0L);
        o.setFeetId(1532093990L);
        o.setFaceTex(0L);
        o.setFacePat(0L);
        o.setFaceMask(0L);
        o.setFaceId(4267756678L);
        o.setBodyTex(0L);
        o.setBodyPat(0L);
        o.setBodyMask(0L);
        o.setBodyId(3691343236L);
        o.setAttitude("0");
        o.setArmsId(0L);
        return o;
    }

    private Map<String, Object> serializeOutfit(UserOutfit o) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("wing", outfitPart(o.getWingTex(), o.getWingPat(), o.getWingMask(), o.getWingId()));
        map.put("voice", o.getVoice());
        map.put("seed", o.getSeed());
        map.put("scale", o.getScale());
        map.put("refreshversion", o.getRefreshversion());
        map.put("prop", outfitPart(o.getPropTex(), o.getPropPat(), o.getPropMask(), o.getPropId()));
        map.put("neck", outfitPart(o.getNeckTex(), o.getNeckPat(), o.getNeckMask(), o.getNeckId()));
        map.put("mask", outfitPart(o.getMaskTex(), o.getMaskPat(), o.getMaskMask(), o.getMaskId()));
        map.put("horn", outfitPart(o.getHornTex(), o.getHornPat(), o.getHornMask(), o.getHornId()));
        map.put("height", o.getHeight());
        map.put("hat", outfitPart(o.getHatTex(), o.getHatPat(), o.getHatMask(), o.getHatId()));
        map.put("hair", outfitPart(o.getHairTex(), o.getHairPat(), o.getHairMask(), o.getHairId()));
        map.put("feet", outfitPart(o.getFeetTex(), o.getFeetPat(), o.getFeetMask(), o.getFeetId()));
        map.put("face", outfitPart(o.getFaceTex(), o.getFacePat(), o.getFaceMask(), o.getFaceId()));
        map.put("body", outfitPart(o.getBodyTex(), o.getBodyPat(), o.getBodyMask(), o.getBodyId()));
        map.put("attitude", StrUtil.blankToDefault(o.getAttitude(), "0"));
        map.put("arms", Map.of("id", o.getArmsId() != null ? o.getArmsId() : 0L));
        return map;
    }

    private Map<String, Object> outfitPart(Long tex, Long pat, Long mask, Long id) {
        Map<String, Object> part = new LinkedHashMap<>();
        part.put("tex", tex != null ? tex : 0L);
        part.put("pat", pat != null ? pat : 0L);
        part.put("mask", mask != null ? mask : 0L);
        part.put("id", id != null ? id : 0L);
        return part;
    }

    private void applyOutfitPatch(UserOutfit o, Map<String, Object> data) {
        if (data.get("body") instanceof Map<?, ?> m) {
            o.setBodyTex(parseLong(m.get("tex"), 0L));
            o.setBodyPat(parseLong(m.get("pat"), 0L));
            o.setBodyMask(parseLong(m.get("mask"), 0L));
            o.setBodyId(parseLong(m.get("id"), 3691343236L));
        }
        if (data.get("wing") instanceof Map<?, ?> m) {
            o.setWingTex(parseLong(m.get("tex"), 0L));
            o.setWingPat(parseLong(m.get("pat"), 0L));
            o.setWingMask(parseLong(m.get("mask"), 0L));
            o.setWingId(parseLong(m.get("id"), 2245279351L));
        }
        if (data.get("hair") instanceof Map<?, ?> m) {
            o.setHairTex(parseLong(m.get("tex"), 0L));
            o.setHairPat(parseLong(m.get("pat"), 0L));
            o.setHairMask(parseLong(m.get("mask"), 0L));
            o.setHairId(parseLong(m.get("id"), 1229053584L));
        }
        if (data.get("mask") instanceof Map<?, ?> m) {
            o.setMaskTex(parseLong(m.get("tex"), 0L));
            o.setMaskPat(parseLong(m.get("pat"), 0L));
            o.setMaskMask(parseLong(m.get("mask"), 0L));
            o.setMaskId(parseLong(m.get("id"), 3663390882L));
        }
        if (data.get("neck") instanceof Map<?, ?> m) {
            o.setNeckTex(parseLong(m.get("tex"), 0L));
            o.setNeckPat(parseLong(m.get("pat"), 0L));
            o.setNeckMask(parseLong(m.get("mask"), 0L));
            o.setNeckId(parseLong(m.get("id"), 3800884691L));
        }
        if (data.get("feet") instanceof Map<?, ?> m) {
            o.setFeetTex(parseLong(m.get("tex"), 0L));
            o.setFeetPat(parseLong(m.get("pat"), 0L));
            o.setFeetMask(parseLong(m.get("mask"), 0L));
            o.setFeetId(parseLong(m.get("id"), 1532093990L));
        }
        if (data.get("horn") instanceof Map<?, ?> m) {
            o.setHornTex(parseLong(m.get("tex"), 0L));
            o.setHornPat(parseLong(m.get("pat"), 0L));
            o.setHornMask(parseLong(m.get("mask"), 0L));
            o.setHornId(parseLong(m.get("id"), 3680499229L));
        }
        if (data.get("arms") instanceof Map<?, ?> m) {
            o.setArmsId(parseLong(m.get("id"), 0L));
        }
        if (data.get("prop") instanceof Map<?, ?> m) {
            o.setPropTex(parseLong(m.get("tex"), 0L));
            o.setPropPat(parseLong(m.get("pat"), 0L));
            o.setPropMask(parseLong(m.get("mask"), 0L));
            o.setPropId(parseLong(m.get("id"), 2035109393L));
        }
        if (data.get("hat") instanceof Map<?, ?> m) {
            o.setHatTex(parseLong(m.get("tex"), 0L));
            o.setHatPat(parseLong(m.get("pat"), 0L));
            o.setHatMask(parseLong(m.get("mask"), 0L));
            o.setHatId(parseLong(m.get("id"), 1470462579L));
        }
        if (data.get("face") instanceof Map<?, ?> m) {
            o.setFaceTex(parseLong(m.get("tex"), 0L));
            o.setFacePat(parseLong(m.get("pat"), 0L));
            o.setFaceMask(parseLong(m.get("mask"), 0L));
            o.setFaceId(parseLong(m.get("id"), 4267756678L));
        }
        if (data.containsKey("height") && data.get("height") instanceof Number n) {
            o.setHeight(n.doubleValue());
        }
        if (data.containsKey("scale") && data.get("scale") instanceof Number n) {
            o.setScale(n.doubleValue());
        }
        if (data.containsKey("voice")) {
            o.setVoice(parseLong(data.get("voice"), 9L));
        }
        if (data.containsKey("attitude") && data.get("attitude") != null) {
            o.setAttitude(String.valueOf(data.get("attitude")));
        }
        if (data.containsKey("seed")) {
            o.setSeed(parseLong(data.get("seed"), 16515L));
        }
    }

    private List<LevelPickup> seedDefaultLevelPickups(String userId, long level) {
        List<LevelPickup> list = List.of(
                createPickup(userId, level, "CandlespaceBlizz", "social_blizz_sm", "social_blizzard", 1000L, 6L, 1439L),
                createPickup(userId, level, "CandlespaceBlizz", "social_blizz_lg", "social_blizzard", 1000L, 4L, 1439L),
                createPickup(userId, level, "CandlespaceSnowHutFire", "social_snowhutfire_sm", "social_blizzard", 1000L, 6L, 1439L),
                createPickup(userId, level, "CandlespaceSnowHutFire", "social_snowhutfire_lg", "social_blizzard", 1000L, 4L, 1439L),
                createPickup(userId, level, "RainbowEvent", "social_rainbow_on", "event_rainbow", 500L, 6L, 20160L),
                createPickup(userId, level, "SakuraEmitterBlooming", "global_bloom_sakura_bloom_wax02", "event_bloom_2022", 1000L, 12L, 4320L),
                createPickup(userId, level, "SakuraEmitterBlooming", "global_bloom_sakura_bloom_wax01", "event_bloom_2022", 1000L, 36L, 4320L),
                createPickup(userId, level, "SakuraEmitterFalling", "global_bloom_sakura_fall_wax02", "event_bloom_2022", 1000L, 6L, 8640L),
                createPickup(userId, level, "SakuraEmitterFalling", "global_bloom_sakura_fall_wax01", "event_bloom_2022", 1000L, 9L, 4320L)
        );
        levelPickupService.saveBatch(list);
        return list;
    }

    private LevelPickup createPickup(String userId, long level, String emitterName, String eventName,
                                     String poolName, long poolAmount, long emitInterval, long activeDuration) {
        LevelPickup p = new LevelPickup();
        p.setUserId(userId);
        p.setLevel(level);
        p.setEmitterName(emitterName);
        p.setEventName(eventName);
        p.setPreactiveDuration(0L);
        p.setPoolName(poolName);
        p.setPoolAmount(poolAmount);
        p.setLastChunkSeq(-1L);
        p.setEmitInterval(emitInterval);
        p.setCurrencyType("wax");
        p.setCollected(0L);
        p.setChunksPerEmit("social_rainbow_on".equals(eventName) ? 2L : 1L);
        p.setChunkSizeLikelihood("[1.0, 0.0, 0.0]");
        p.setChunkSizeAmount("[1, 0, 0]");
        p.setActiveDuration(activeDuration);
        return p;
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

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> parseJsonArray(String raw) {
        if (StrUtil.isBlank(raw)) {
            return List.of();
        }
        try {
            JSONArray arr = JSONUtil.parseArray(raw);
            List<Map<String, Object>> result = new ArrayList<>(arr.size());
            for (int i = 0; i < arr.size(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                if (obj != null) {
                    result.add(new LinkedHashMap<>((Map<String, Object>) (Map<?, ?>) obj));
                }
            }
            return result;
        } catch (Exception ex) {
            return List.of();
        }
    }

    private List<Object> parseJsonPrimitiveList(String raw, List<Object> fallback) {
        if (StrUtil.isBlank(raw)) {
            return fallback;
        }
        try {
            return new ArrayList<>(JSONUtil.parseArray(raw));
        } catch (Exception ex) {
            return fallback;
        }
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

    private Object parseLongOrString(String val) {
        if (val == null) {
            return 0L;
        }
        try {
            return Long.parseLong(val);
        } catch (NumberFormatException ex) {
            return val;
        }
    }
}
