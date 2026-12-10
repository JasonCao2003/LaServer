package com.laserver.api.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.laserver.api.dto.message.ClaimMessageGiftRequest;
import com.laserver.api.dto.message.GetPendingMessagesRequest;
import com.laserver.api.dto.message.GiveCandleRequest;
import com.laserver.api.dto.message.SendMessageRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.pojo.FreeGift;
import com.laserver.api.pojo.FriendStatus;
import com.laserver.api.pojo.Friendship;
import com.laserver.api.pojo.User;
import com.laserver.api.pojo.UserCurrency;
import com.laserver.api.pojo.UserInitialization;
import com.laserver.api.pojo.UserOutfit;
import com.laserver.api.pojo.UserWingBuff;
import com.laserver.api.service.AccountMessageService;
import com.laserver.api.service.FreeGiftService;
import com.laserver.api.service.FriendStatusService;
import com.laserver.api.service.FriendshipService;
import com.laserver.api.service.UserCurrencyService;
import com.laserver.api.service.UserInitializationService;
import com.laserver.api.service.UserOutfitService;
import com.laserver.api.service.UserService;
import com.laserver.api.service.UserWingBuffService;
import com.laserver.api.util.ConfigFileReader;
import com.laserver.api.util.FriendEntryHelper;
import com.laserver.api.util.PendingMessageBroker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 账号消息、聊天、送蜡烛与礼物领取服务实现（对应 LaServer_PY account/*message* / give_candle / send）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountMessageServiceImpl implements AccountMessageService {

    private static final double DEFAULT_SCALE = 0.22549559;
    private static final double DEFAULT_HEIGHT = 1.93536222;
    private static final long GIFT_TTL_SECONDS = 30L * 24L * 3600L;

    private static final Pattern SIZE_PATTERN = Pattern.compile("^s:\\s*(-?[\\d.]+)\\s+h:\\s*(-?[\\d.]+)$");
    private static final Pattern CURRENCY_PATTERN = Pattern.compile("^(蜡烛|爱心|烛火|爱心烛火)(-?[\\d.]+)$");

    private static final List<String> GIFT_ENUM = List.of(
            "", "gift_rainbow", "gift", "gift_wax", "gift_ap",
            "social_feed_reward", "gift_heart_wax", "gift_hearts", "gift_scandle"
    );

    private record GiftSpec(String payCurrency, long payAmount, String recvCurrency, long recvAmount) {
    }

    private static final Map<String, GiftSpec> GIFT_SPECS = Map.of(
            "gift_heart_wax", new GiftSpec(null, 0L, "heart_wax", 5L),
            "gift_wax", new GiftSpec(null, 0L, "wax", 5L),
            "gift_hearts", new GiftSpec("candles", 3L, "heart", 1L),
            "gift", new GiftSpec("candles", 3L, "heart", 1L),
            "gift_scandle", new GiftSpec(null, 0L, "season_candle", 1L),
            "gift_ap", new GiftSpec(null, 0L, null, 0L),
            "gift_rainbow", new GiftSpec(null, 0L, null, 0L),
            "social_feed_reward", new GiftSpec(null, 0L, null, 0L)
    );

    private final UserService userService;
    private final UserCurrencyService userCurrencyService;
    private final UserOutfitService userOutfitService;
    private final UserWingBuffService userWingBuffService;
    private final UserInitializationService userInitializationService;
    private final FreeGiftService freeGiftService;
    private final FriendshipService friendshipService;
    private final FriendStatusService friendStatusService;
    private final FriendEntryHelper friendEntryHelper;
    private final ConfigFileReader configFileReader;
    private final PendingMessageBroker pendingMessageBroker;

    @Override
    public Map<String, Object> getPendingMessages(GetPendingMessagesRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing user or session");
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session");
        }

        double waitSec = req.getWait() != null ? Math.min(Math.max(req.getWait(), 0.0), 30.0) : 0.0;
        long maxWaitMs = (long) (waitSec * 1000L);
        List<Map<String, Object>> queued = pendingMessageBroker.drain(user.getId(), maxWaitMs);

        long nowMs = System.currentTimeMillis();
        List<Map<String, Object>> recvdMessages = new ArrayList<>();
        for (Map<String, Object> msg : queued) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("type", msg.getOrDefault("type", "chat"));
            entry.put("sender_id", msg.getOrDefault("sender_id", "unknown"));
            entry.put("msg_id", msg.getOrDefault("msg_id", IdUtil.fastUUID()));
            entry.put("msg", msg.getOrDefault("msg", ""));
            entry.put("ch", msg.getOrDefault("ch", "global"));
            entry.put("timestamp", msg.getOrDefault("timestamp", nowMs));
            entry.put("result", "success");
            recvdMessages.add(entry);
        }

        long now = nowMs / 1000L;
        List<FreeGift> sentGifts = freeGiftService.lambdaQuery()
                .eq(FreeGift::getSenderId, user.getId())
                .eq(FreeGift::getReceived, false)
                .and(w -> w.isNull(FreeGift::getExpiresAt).or().gt(FreeGift::getExpiresAt, now))
                .orderByAsc(FreeGift::getSentAt)
                .list();
        List<FreeGift> recvdGifts = freeGiftService.lambdaQuery()
                .eq(FreeGift::getReceiverId, user.getId())
                .eq(FreeGift::getReceived, false)
                .and(w -> w.isNull(FreeGift::getExpiresAt).or().gt(FreeGift::getExpiresAt, now))
                .orderByAsc(FreeGift::getSentAt)
                .list();

        List<Map<String, Object>> setSentMessages = new ArrayList<>(sentGifts.size());
        for (FreeGift g : sentGifts) {
            setSentMessages.add(toSentEntry(g));
        }
        for (FreeGift g : recvdGifts) {
            recvdMessages.add(toRecvdMessageEntry(g));
        }

        return Map.of(
                "set_sent_messages", setSentMessages,
                "set_recvd_messages", recvdMessages
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> sendChatMessage(SendMessageRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            return Map.of("result", "error", "message", "Invalid request data");
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            return Map.of("result", "error", "message", "Invalid session");
        }

        String message = StrUtil.nullToEmpty(req.resolveChatMessage());
        String stripped = message.trim();
        String channel = req.resolveChannel();

        Map<String, Object> commandResult = tryHandleChatCommand(user, stripped, channel);
        if (commandResult != null) {
            return commandResult;
        }

        long nowMs = System.currentTimeMillis();
        String msgId = IdUtil.fastUUID();
        Map<String, Object> chatMsg = new LinkedHashMap<>();
        chatMsg.put("type", "chat");
        chatMsg.put("sender_id", user.getId());
        chatMsg.put("msg_id", msgId);
        chatMsg.put("msg", message);
        chatMsg.put("ch", channel);
        chatMsg.put("timestamp", nowMs);
        broadcastToAllUsers(chatMsg);

        return Map.of("result", "success", "msg_id", msgId, "timestamp", nowMs);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> sendMessage(SendMessageRequest req) {
        if (req != null && StrUtil.isNotEmpty(req.resolveChatMessage())) {
            return sendChatMessage(req);
        }
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            return Map.of("result", "error", "error", "Invalid request body");
        }
        String rawTarget = req.resolveTarget();
        if (StrUtil.isBlank(rawTarget)) {
            return Map.of("result", "error", "error", "Missing target");
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            return Map.of("result", "error", "error", "Invalid session");
        }

        String targetId = rawTarget.split(":")[0];
        Object rawGiftType = req.getGiftType() != null ? req.getGiftType() : req.getType();
        String giftName = normalizeGiftType(rawGiftType);
        if (StrUtil.isBlank(giftName)) {
            return Map.of(
                    "result", "error",
                    "error", "Unknown gift_type",
                    "currency", currencySnapshot(user.getId())
            );
        }

        friendEntryHelper.ensurePlaceholderUser(targetId);

        GiftSpec spec = GIFT_SPECS.getOrDefault(giftName, new GiftSpec(null, 0L, null, 0L));
        if (StrUtil.isNotBlank(spec.payCurrency()) && spec.payAmount() > 0L) {
            UserCurrency senderCur = userCurrencyService.ensureUserCurrency(user.getId());
            long current = getCurrencyAmount(senderCur, spec.payCurrency());
            if (current < spec.payAmount()) {
                return Map.of(
                        "result", "error",
                        "error", "Not enough currency",
                        "currency", currencySnapshot(user.getId())
                );
            }
            setCurrencyAmount(senderCur, spec.payCurrency(), current - spec.payAmount());
            senderCur.setUpdatedAt(LocalDateTime.now());
            userCurrencyService.updateById(senderCur);
        }

        long now = System.currentTimeMillis() / 1000L;
        long nowMs = System.currentTimeMillis();
        FreeGift gift = new FreeGift();
        gift.setSenderId(user.getId());
        gift.setReceiverId(targetId);
        gift.setGiftType(giftName);
        gift.setGiftId(String.valueOf(ThreadLocalRandom.current().nextInt(100000000, 999999999)));
        gift.setSentAt(now);
        gift.setReceived(false);
        gift.setExpiresAt(now + GIFT_TTL_SECONDS);
        gift.setCreatedAt(LocalDateTime.now());
        freeGiftService.save(gift);

        Map<String, Object> entry = toSentEntry(gift);
        entry.put("timestamp", nowMs);

        Map<String, Object> queueMsg = new LinkedHashMap<>();
        queueMsg.put("type", "gift");
        queueMsg.put("sender_id", user.getId());
        queueMsg.put("msg_id", String.valueOf(entry.get("msg_id")));
        queueMsg.put("msg", giftName);
        queueMsg.put("ch", "gift");
        queueMsg.put("timestamp", nowMs);
        queueMsg.put("result", "success");
        pendingMessageBroker.enqueue(targetId, queueMsg);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("res", "ok");
        resp.put("result", "ok");
        resp.put("currency", currencySnapshot(user.getId()));
        resp.put("sent_message", entry);
        resp.put("timestamp", nowMs);
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> giveCandle(GiveCandleRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "invalid session");
        }

        String rawTarget = req.resolveTarget();
        if (StrUtil.isBlank(rawTarget)) {
            return giveCandleFailure("missing_target_or_ability", user.getId());
        }
        String targetId = rawTarget.split(":")[0];
        friendEntryHelper.ensurePlaceholderUser(targetId);

        int abilityId = req.getAbilityId() != null ? req.getAbilityId() : 0;
        int abilityCost = req.getAbilityCost() != null ? req.getAbilityCost() : 0;

        Map<Integer, JSONObject> abilityTable = loadAbilityTable();
        JSONObject def = abilityTable.get(abilityId);
        int defCost = def != null ? def.getInt("cost", 0) : 0;
        int cost = Math.max(0, abilityCost > 0 ? abilityCost : defCost);
        boolean isWax = cost <= 0;

        String curType = def != null ? StrUtil.blankToDefault(def.getStr("currency_type"), "candles") : "candles";
        if (!isSupportedCurrency(curType)) {
            curType = "candles";
        }
        boolean isPermanent = def == null || def.getBool("permanent", true);
        String rewardType = def != null ? StrUtil.nullToEmpty(def.getStr("reward_type")).trim() : "";
        long rewardAmount = def != null ? def.getLong("reward_amount", 0L) : 0L;
        List<Integer> abilityIds = expandAbilityIds(abilityId, def);

        friendEntryHelper.ensureRelationship(user.getId(), targetId, true);
        FriendStatus status = findFriendStatus(user.getId(), targetId);
        if (status == null) {
            return giveCandleFailure("not_friends", user.getId());
        }

        boolean already = abilityId > 0 && friendEntryHelper.parseIntList(status.getAbilities()).contains(abilityId);
        boolean charged = false;

        UserCurrency senderCur = userCurrencyService.ensureUserCurrency(user.getId());
        long given = status.getGiven() != null ? status.getGiven() : 0L;
        if (!(isPermanent && already && given > 0L) && !isWax) {
            long balance = getCurrencyAmount(senderCur, curType);
            setCurrencyAmount(senderCur, curType, Math.max(0L, balance - cost));
            senderCur.setUpdatedAt(LocalDateTime.now());
            userCurrencyService.updateById(senderCur);
            charged = true;
        }

        grantAbilities(status, abilityIds);
        FriendStatus otherStatus = findFriendStatus(targetId, user.getId());
        if (otherStatus != null) {
            grantAbilities(otherStatus, abilityIds);
            otherStatus.setLocalSoftDeleted(false);
            if (charged) {
                otherStatus.setRecvd((otherStatus.getRecvd() != null ? otherStatus.getRecvd() : 0L) + 1L);
            }
            if (StrUtil.isNotBlank(otherStatus.getNickname())) {
                friendEntryHelper.clearHint(otherStatus, FriendEntryHelper.NAMING_HINT_ID);
            }
            otherStatus.setUpdatedAt(LocalDateTime.now());
            friendStatusService.updateById(otherStatus);
        }
        if (StrUtil.isNotBlank(status.getNickname())) {
            friendEntryHelper.clearHint(status, FriendEntryHelper.NAMING_HINT_ID);
        }

        if (charged && StrUtil.isNotBlank(rewardType) && rewardAmount > 0L && isSupportedCurrency(rewardType)) {
            UserCurrency targetCur = userCurrencyService.ensureUserCurrency(targetId);
            setCurrencyAmount(targetCur, rewardType, getCurrencyAmount(targetCur, rewardType) + rewardAmount);
            targetCur.setUpdatedAt(LocalDateTime.now());
            userCurrencyService.updateById(targetCur);
        }

        if (charged) {
            status.setGiven(given + 1L);
        }
        status.setLocalSoftDeleted(false);
        if (status.getWhenCreated() == null || status.getWhenCreated() <= 0L) {
            status.setWhenCreated(System.currentTimeMillis() / 1000L);
        }
        status.setUpdatedAt(LocalDateTime.now());
        friendStatusService.updateById(status);

        List<FreeGift> sentGifts = freeGiftService.lambdaQuery()
                .eq(FreeGift::getSenderId, user.getId())
                .eq(FreeGift::getReceived, false)
                .orderByAsc(FreeGift::getSentAt)
                .list();
        List<Map<String, Object>> sentMessages = new ArrayList<>(sentGifts.size() + 1);
        for (FreeGift g : sentGifts) {
            sentMessages.add(toSentEntry(g));
        }
        if (isWax) {
            sentMessages.add(queueWaxGiftMessage(user.getId(), targetId));
        }

        Map<String, Object> trustUpdate = new LinkedHashMap<>();
        trustUpdate.put("result", "ok");
        trustUpdate.put("applied", true);
        trustUpdate.put("target_player", targetId);
        trustUpdate.put("xp_delta", 0);
        trustUpdate.put("xp", 999999);
        trustUpdate.put("tier", 999);
        trustUpdate.put("source", def != null ? StrUtil.blankToDefault(def.getStr("trust_activity"), "fake_full_trust") : "fake_full_trust");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("res", "ok");
        body.put("result", true);
        body.put("currency", currencySnapshot(user.getId()));
        body.put("update_friends", List.of(toGiveCandleFriendEntry(targetId, status)));
        body.put("set_sent_messages", sentMessages);
        body.put("set_friend_count", countFriends(user.getId()));
        body.put("update_online_friends", List.of(Map.of("friend_id", targetId, "level_id", 0)));
        body.put("trust_update", trustUpdate);
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> claimMessageGift(ClaimMessageGiftRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            return Map.of("result", "invalid");
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            return Map.of("result", "invalid");
        }

        String fromId = StrUtil.isNotBlank(req.getFromId()) ? req.getFromId().split(":")[0] : null;
        List<String> ids = extractClaimedIds(req);
        List<FreeGift> claimed = new ArrayList<>();
        long now = System.currentTimeMillis() / 1000L;

        if (!ids.isEmpty()) {
            for (String gid : ids) {
                FreeGift gift = freeGiftService.lambdaQuery()
                        .eq(FreeGift::getReceiverId, user.getId())
                        .eq(FreeGift::getGiftId, gid)
                        .eq(FreeGift::getReceived, false)
                        .one();
                if (gift != null && (fromId == null || fromId.equals(gift.getSenderId()))) {
                    markGiftClaimed(gift, user.getId(), now);
                    claimed.add(gift);
                }
            }
        } else if (StrUtil.isNotBlank(fromId)) {
            List<FreeGift> recvd = freeGiftService.lambdaQuery()
                    .eq(FreeGift::getReceiverId, user.getId())
                    .eq(FreeGift::getSenderId, fromId)
                    .eq(FreeGift::getReceived, false)
                    .list();
            for (FreeGift gift : recvd) {
                markGiftClaimed(gift, user.getId(), now);
                claimed.add(gift);
            }
        } else {
            return Map.of("result", "invalid");
        }

        List<Map<String, Object>> setRecvdMessages = new ArrayList<>(claimed.size());
        for (FreeGift g : claimed) {
            setRecvdMessages.add(toRecvdMessageEntry(g));
        }

        long badge = freeGiftService.lambdaQuery()
                .eq(FreeGift::getReceiverId, user.getId())
                .eq(FreeGift::getReceived, false)
                .and(w -> w.isNull(FreeGift::getExpiresAt).or().gt(FreeGift::getExpiresAt, now))
                .count();

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("result", "ok");
        resp.put("currency", currencySnapshot(user.getId()));
        resp.put("set_recvd_messages", setRecvdMessages);
        resp.put("set_app_badge_number", badge);
        resp.put("get_buffs", List.of());
        resp.put("get_buffs_sign", SecureUtil.sha256("[]"));
        return resp;
    }

    private Map<String, Object> tryHandleChatCommand(User user, String stripped, String channel) {
        if ("身高回归默认".equals(stripped)) {
            updateOutfitScaleAndHeight(user, DEFAULT_SCALE, DEFAULT_HEIGHT);
            String msgId = broadcastSystem(channel,
                    "已恢复默认身高: 比例=" + DEFAULT_SCALE + ", 高度=" + DEFAULT_HEIGHT + "。设置已生效，请重新登录。");
            return Map.of("result", "success", "msg_id", msgId, "system_message", "身高已恢复默认值，请重新登录以生效");
        }

        Matcher sizeMatch = SIZE_PATTERN.matcher(stripped);
        if (sizeMatch.matches()) {
            double scale = Double.parseDouble(sizeMatch.group(1));
            double height = Double.parseDouble(sizeMatch.group(2));
            updateOutfitScaleAndHeight(user, scale, height);
            String msgId = broadcastSystem(channel,
                    "已更新角色尺寸: 比例=" + scale + ", 高度=" + height + "。设置已生效，请重新登录。");
            return Map.of("result", "success", "msg_id", msgId, "system_message", "角色尺寸已更新，请重新登录以生效");
        }

        Matcher curMatch = CURRENCY_PATTERN.matcher(stripped);
        if (curMatch.matches()) {
            String cnKey = curMatch.group(1);
            long val = (long) Double.parseDouble(curMatch.group(2));
            String dbKey = switch (cnKey) {
                case "蜡烛" -> "candles";
                case "爱心" -> "heart";
                case "烛火" -> "wax";
                case "爱心烛火" -> "heart_wax";
                default -> null;
            };
            if (dbKey != null) {
                UserCurrency cur = userCurrencyService.ensureUserCurrency(user.getId());
                setCurrencyAmount(cur, dbKey, val);
                cur.setUpdatedAt(LocalDateTime.now());
                userCurrencyService.updateById(cur);
                invalidateSession(user);
                String msgId = broadcastSystem(channel, "已更新" + cnKey + "为: " + val + "。设置已生效，请重新登录。");
                return Map.of("result", "success", "msg_id", msgId, "system_message", cnKey + "已更新，请重新登录以生效");
            }
        }

        if ("无翼".equals(stripped)) {
            userWingBuffService.lambdaUpdate()
                    .eq(UserWingBuff::getUserId, user.getId())
                    .remove();
            markUserInitialized(user.getId());
            String msgId = broadcastSystem(channel, "已清空所有光翼数据。设置已生效。");
            return Map.of("result", "success", "msg_id", msgId, "system_message", "已清空所有光翼数据");
        }

        if ("恢复光翼".equals(stripped)) {
            JSONObject cfg = configFileReader.readJsonObject("all_wing_buffs.json");
            if (cfg == null) {
                return Map.of("result", "error", "system_message", "配置文件不存在，无法恢复光翼");
            }
            userWingBuffService.lambdaUpdate()
                    .eq(UserWingBuff::getUserId, user.getId())
                    .remove();
            JSONArray arr = cfg.getJSONArray("wing_buffs");
            long now = System.currentTimeMillis() / 1000L;
            List<UserWingBuff> rows = new ArrayList<>();
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject item = arr.getJSONObject(i);
                    if (item == null) {
                        continue;
                    }
                    UserWingBuff wb = new UserWingBuff();
                    wb.setUserId(user.getId());
                    wb.setName(item.getStr("name", ""));
                    wb.setCollected(true);
                    wb.setDeposited(item.getBool("deposited", false));
                    wb.setLastConversion(item.getLong("last_conversion", 0L));
                    wb.setDepositId(item.getLong("deposit_id", 0L));
                    wb.setCreatedAt(now);
                    wb.setUpdatedAt(now);
                    rows.add(wb);
                }
            }
            if (!rows.isEmpty()) {
                userWingBuffService.saveBatch(rows);
            }
            markUserInitialized(user.getId());
            String msgId = broadcastSystem(channel, "已从配置文件中恢复" + rows.size() + "个光翼。设置已生效。");
            return Map.of("result", "success", "msg_id", msgId, "system_message", "已恢复" + rows.size() + "个光翼");
        }

        return null;
    }

    private void updateOutfitScaleAndHeight(User user, double scale, double height) {
        UserOutfit outfit = userOutfitService.lambdaQuery()
                .eq(UserOutfit::getUserId, user.getId())
                .one();
        if (outfit == null) {
            outfit = new UserOutfit();
            outfit.setUserId(user.getId());
            outfit.setScale(scale);
            outfit.setHeight(height);
            outfit.setUpdatedAt(LocalDateTime.now());
            userOutfitService.save(outfit);
        } else {
            outfit.setScale(scale);
            outfit.setHeight(height);
            outfit.setUpdatedAt(LocalDateTime.now());
            userOutfitService.updateById(outfit);
        }
        invalidateSession(user);
    }

    private void invalidateSession(User user) {
        user.setSession(IdUtil.fastSimpleUUID());
        userService.updateById(user);
    }

    private void markUserInitialized(String userId) {
        long now = System.currentTimeMillis() / 1000L;
        UserInitialization init = userInitializationService.lambdaQuery()
                .eq(UserInitialization::getUserId, userId)
                .one();
        if (init == null) {
            init = new UserInitialization();
            init.setUserId(userId);
            init.setIsInitialized(true);
            init.setCreatedAt(now);
            init.setUpdatedAt(now);
            userInitializationService.save(init);
        } else {
            init.setIsInitialized(true);
            init.setUpdatedAt(now);
            userInitializationService.updateById(init);
        }
    }

    private String broadcastSystem(String channel, String content) {
        String msgId = IdUtil.fastUUID();
        Map<String, Object> sysMsg = new LinkedHashMap<>();
        sysMsg.put("type", "system");
        sysMsg.put("sender_id", "system");
        sysMsg.put("msg_id", msgId);
        sysMsg.put("msg", content);
        sysMsg.put("ch", channel);
        sysMsg.put("timestamp", System.currentTimeMillis());
        broadcastToAllUsers(sysMsg);
        return msgId;
    }

    private void broadcastToAllUsers(Map<String, Object> message) {
        List<User> users = userService.lambdaQuery().select(User::getId).list();
        List<String> ids = new ArrayList<>(users.size());
        for (User u : users) {
            if (StrUtil.isNotBlank(u.getId())) {
                ids.add(u.getId());
            }
        }
        pendingMessageBroker.broadcast(ids, message);
    }

    private void markGiftClaimed(FreeGift gift, String receiverId, long now) {
        gift.setReceived(true);
        gift.setReceivedAt(now);
        freeGiftService.updateById(gift);

        GiftSpec spec = GIFT_SPECS.get(gift.getGiftType());
        if (spec != null && StrUtil.isNotBlank(spec.recvCurrency()) && spec.recvAmount() > 0L) {
            UserCurrency cur = userCurrencyService.ensureUserCurrency(receiverId);
            setCurrencyAmount(cur, spec.recvCurrency(), getCurrencyAmount(cur, spec.recvCurrency()) + spec.recvAmount());
            cur.setUpdatedAt(LocalDateTime.now());
            userCurrencyService.updateById(cur);
        }
    }

    private List<String> extractClaimedIds(ClaimMessageGiftRequest req) {
        List<String> ids = new ArrayList<>();
        if (req.getGiftId() != null) {
            ids.add(String.valueOf(req.getGiftId()));
        }
        collectIds(req.getGiftIds(), ids);
        collectIds(req.getMessages(), ids);
        collectIds(req.getGifts(), ids);
        return ids;
    }

    private void collectIds(List<Object> source, List<String> out) {
        if (source == null) {
            return;
        }
        for (Object item : source) {
            if (item instanceof Map<?, ?> m && m.get("gift_id") != null) {
                out.add(String.valueOf(m.get("gift_id")));
            } else if (item != null) {
                out.add(String.valueOf(item));
            }
        }
    }

    private Map<String, Object> queueWaxGiftMessage(String senderId, String targetId) {
        long msgId = System.currentTimeMillis() % 2147483647L;
        Map<String, Object> gift = new LinkedHashMap<>();
        gift.put("msg_id", msgId);
        gift.put("type", "gift_heart_wax");
        gift.put("to_id", targetId);
        gift.put("currency_type", "");
        gift.put("currency_count", 0);
        gift.put("recvd", false);
        gift.put("gift_id", msgId);

        Map<String, Object> queueMsg = new LinkedHashMap<>();
        queueMsg.put("type", "gift_heart_wax");
        queueMsg.put("sender_id", senderId);
        queueMsg.put("msg_id", String.valueOf(msgId));
        queueMsg.put("msg", JSONUtil.toJsonStr(Map.of("gift_id", msgId, "currency_type", "", "currency_count", 0)));
        queueMsg.put("ch", "gift");
        queueMsg.put("timestamp", System.currentTimeMillis());
        queueMsg.put("result", "success");
        pendingMessageBroker.enqueue(targetId, queueMsg);
        return gift;
    }

    private Map<String, Object> giveCandleFailure(String result, String userId) {
        Map<String, Object> trustUpdate = new LinkedHashMap<>();
        trustUpdate.put("result", result);
        trustUpdate.put("applied", false);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("res", "ok");
        body.put("result", result);
        body.put("currency", currencySnapshot(userId));
        body.put("update_friends", List.of());
        body.put("set_sent_messages", List.of());
        body.put("set_friend_count", countFriends(userId));
        body.put("update_online_friends", List.of());
        body.put("trust_update", trustUpdate);
        return body;
    }

    private Map<String, Object> toGiveCandleFriendEntry(String friendId, FriendStatus status) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("abilities", friendEntryHelper.parseIntList(status.getAbilities()));
        entry.put("friend_id", friendId);
        entry.put("given", status.getGiven() != null ? status.getGiven() : 0L);
        entry.put("hints", friendEntryHelper.parseIntList(status.getHints()));
        entry.put("last_seen_outfit", null);
        entry.put("level", status.getLevel() != null ? status.getLevel() : 1L);
        entry.put("nickname", StrUtil.nullToEmpty(status.getNickname()));
        entry.put("recvd", status.getRecvd() != null ? status.getRecvd() : 0L);
        entry.put("soft_deleted", null);
        entry.put("they_soft_deleted", null);
        entry.put("unlinked_star_sku", "");
        entry.put("when_created", friendEntryHelper.formatIsoTimestamp(status.getWhenCreated(), status.getCreatedAt()));
        return entry;
    }

    private Map<String, Object> toSentEntry(FreeGift g) {
        GiftSpec spec = GIFT_SPECS.getOrDefault(g.getGiftType(), new GiftSpec(null, 0L, null, 0L));
        long numericId = parseGiftId(g.getGiftId(), g.getId());
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("currency_count", spec.payAmount());
        entry.put("currency_type", StrUtil.nullToEmpty(spec.payCurrency()));
        entry.put("gift_id", numericId);
        entry.put("msg_id", numericId);
        entry.put("recvd", Boolean.TRUE.equals(g.getReceived()));
        entry.put("to_id", g.getReceiverId());
        entry.put("type", g.getGiftType());
        return entry;
    }

    private Map<String, Object> toRecvdMessageEntry(FreeGift g) {
        GiftSpec spec = GIFT_SPECS.getOrDefault(g.getGiftType(), new GiftSpec(null, 0L, null, 0L));
        long numericId = parseGiftId(g.getGiftId(), g.getId());
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("currency_count", spec.recvAmount());
        entry.put("currency_type", StrUtil.nullToEmpty(spec.recvCurrency()));
        entry.put("from_id", g.getSenderId());
        entry.put("gift_id", numericId);
        entry.put("msg_id", numericId);
        entry.put("raw_message", null);
        entry.put("type", g.getGiftType());
        return entry;
    }

    private Map<String, Object> currencySnapshot(String userId) {
        return userCurrencyService.buildCurrencyMap(userCurrencyService.ensureUserCurrency(userId));
    }

    private FriendStatus findFriendStatus(String userId, String friendId) {
        return friendStatusService.lambdaQuery()
                .eq(FriendStatus::getUserId, userId)
                .eq(FriendStatus::getFriendId, friendId)
                .one();
    }

    private long countFriends(String userId) {
        return friendshipService.lambdaQuery()
                .eq(Friendship::getUserId, userId)
                .eq(Friendship::getStatus, "active")
                .count();
    }

    private void grantAbilities(FriendStatus status, List<Integer> toAdd) {
        if (status == null || toAdd.isEmpty()) {
            return;
        }
        Set<Integer> current = new LinkedHashSet<>(friendEntryHelper.parseIntList(status.getAbilities()));
        Set<Integer> hints = new LinkedHashSet<>(friendEntryHelper.parseIntList(status.getHints()));
        for (Integer id : toAdd) {
            if (current.add(id)) {
                hints.add(id);
            }
        }
        status.setAbilities(JSONUtil.toJsonStr(new ArrayList<>(current)));
        status.setHints(JSONUtil.toJsonStr(new ArrayList<>(hints)));
    }

    private Map<Integer, JSONObject> loadAbilityTable() {
        JSONObject root = configFileReader.readJsonObject("relationship_abilities.json");
        Map<Integer, JSONObject> table = new LinkedHashMap<>();
        if (root == null) {
            return table;
        }
        JSONArray defs = root.getJSONArray("relationship_defs");
        if (defs == null) {
            return table;
        }
        for (int i = 0; i < defs.size(); i++) {
            JSONObject d = defs.getJSONObject(i);
            if (d != null && d.getInt("id") != null) {
                table.put(d.getInt("id"), d);
            }
        }
        return table;
    }

    private List<Integer> expandAbilityIds(int abilityId, JSONObject def) {
        Set<Integer> ids = new LinkedHashSet<>();
        if (abilityId > 0) {
            ids.add(abilityId);
        }
        if (def != null && def.getJSONArray("give_also") != null) {
            JSONArray extras = def.getJSONArray("give_also");
            for (int i = 0; i < extras.size(); i++) {
                Integer val = extras.getInt(i);
                if (val != null && val > 0) {
                    ids.add(val);
                }
            }
        }
        return ids.stream().sorted().toList();
    }

    private String normalizeGiftType(Object raw) {
        if (raw == null || raw instanceof Boolean) {
            return "";
        }
        if (raw instanceof Number n) {
            int idx = n.intValue();
            return idx >= 0 && idx < GIFT_ENUM.size() ? GIFT_ENUM.get(idx) : "";
        }
        String text = String.valueOf(raw).trim();
        if (text.isEmpty()) {
            return "";
        }
        if (text.matches("-?\\d+")) {
            int idx = Integer.parseInt(text);
            return idx >= 0 && idx < GIFT_ENUM.size() ? GIFT_ENUM.get(idx) : "";
        }
        return GIFT_SPECS.containsKey(text) ? text : "";
    }

    private boolean isSupportedCurrency(String curType) {
        return Set.of("candles", "heart", "heart_wax", "prestige", "prestige_vip",
                "prestige_wax", "season_candle", "season_wax", "season_wax_14",
                "season_heart", "season_pass_token", "vip", "wax").contains(curType);
    }

    private long getCurrencyAmount(UserCurrency cur, String col) {
        Long val = switch (col) {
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

    private void setCurrencyAmount(UserCurrency cur, String col, long val) {
        switch (col) {
            case "candles" -> cur.setCandles(val);
            case "heart" -> cur.setHeart(val);
            case "heart_wax" -> cur.setHeartWax(val);
            case "prestige" -> cur.setPrestige(val);
            case "prestige_vip" -> cur.setPrestigeVip(val);
            case "prestige_wax" -> cur.setPrestigeWax(val);
            case "season_candle" -> cur.setSeasonCandle(val);
            case "season_wax" -> cur.setSeasonWax(val);
            case "season_wax_14" -> cur.setSeasonWax14(val);
            case "season_heart" -> cur.setSeasonHeart(val);
            case "season_pass_token" -> cur.setSeasonPassToken(val);
            case "vip" -> cur.setVip(val);
            case "wax" -> cur.setWax(val);
            default -> {
            }
        }
    }

    private long parseGiftId(String giftId, Long fallback) {
        if (StrUtil.isNotBlank(giftId) && giftId.matches("\\d+")) {
            return Long.parseLong(giftId);
        }
        return fallback != null ? fallback : 0L;
    }
}
