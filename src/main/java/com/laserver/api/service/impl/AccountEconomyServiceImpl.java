package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.economy.BuyCandleWaxRequest;
import com.laserver.api.dto.economy.ForgeRateVo;
import com.laserver.api.dto.economy.RedeemRewardRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.converter.ForgeRateConverter;
import com.laserver.api.pojo.ForgeRate;
import com.laserver.api.pojo.User;
import com.laserver.api.pojo.UserCurrency;
import com.laserver.api.service.AccountEconomyService;
import com.laserver.api.service.ForgeRateService;
import com.laserver.api.service.UserCurrencyService;
import com.laserver.api.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 账号经济与货币锻造服务实现（迁移自 LaServer_PY get_currency/get_forge_rates/buy_candle_wax 等）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountEconomyServiceImpl implements AccountEconomyService {

    private static final boolean FORGE_ALL_AT_ONCE = true;
    private static final String FORGE_SHORTAGE_MODE = "cap";
    private static final ZoneId PACIFIC_ZONE = ZoneId.of("America/Los_Angeles");

    private static final List<ForgeRateVo> DEFAULT_FORGE_RATES = List.of(
            new ForgeRateVo("wax", 26L, 4L, 0.0, 0.0, 0L, 5L, false, true),
            new ForgeRateVo("color_yellow_wax", 4L, 1L, 0.0, 0.0, 0L, 3L, false, true),
            new ForgeRateVo("color_white_wax", 2L, 1L, 0.0, 0.0, 0L, 1L, false, true),
            new ForgeRateVo("color_red_wax", 5L, 1L, 0.0, 0.0, 0L, 4L, false, true),
            new ForgeRateVo("color_magenta_wax", 4L, 1L, 0.0, 0.0, 0L, 3L, false, true),
            new ForgeRateVo("color_green_wax", 5L, 1L, 0.0, 0.0, 0L, 4L, false, true),
            new ForgeRateVo("color_cyan_wax", 4L, 1L, 0.0, 0.0, 0L, 3L, false, true),
            new ForgeRateVo("color_blue_wax", 5L, 1L, 0.0, 0.0, 0L, 4L, false, true),
            new ForgeRateVo("color_black_wax", 2L, 1L, 0.0, 0.0, 0L, 1L, false, true)
    );

    private static final List<String> FORGE_SOURCE_ORDER = List.of(
            "wax", "color_yellow_wax", "color_white_wax", "color_red_wax",
            "color_magenta_wax", "color_green_wax", "color_cyan_wax",
            "color_blue_wax", "color_black_wax"
    );

    private static final List<String> SOURCE_HINT_KEYS = List.of(
            "forge_currency", "source_type", "source", "forge_type", "forge_source",
            "wax_type", "wax", "currency", "currency_type",
            "candle", "candle_type",
            "type", "kind", "item_type", "resource", "resource_type", "target", "target_type"
    );

    private static final Map<String, String[]> FORGE_TARGETS = Map.of(
            "wax", new String[]{"wax", "candles"},
            "heart_wax", new String[]{"heart_wax", "heart"},
            "season_wax", new String[]{"season_wax", "season_candle"},
            "season_wax_14", new String[]{"season_wax_14", "season_heart"},
            "prestige_wax", new String[]{"prestige_wax", "prestige"},
            "prestige_vip", new String[]{"prestige_vip", "prestige"}
    );

    private static final Map<String, String> TARGET_TO_SOURCE = Map.of(
            "candles", "wax",
            "candle", "wax",
            "heart", "heart_wax",
            "season_candle", "season_wax",
            "season_candles", "season_wax",
            "season_heart", "season_wax_14",
            "prestige", "prestige_wax"
    );

    private static final List<Map<String, Object>> EVENT_CURRENCY_DEFS = buildEventCurrencyDefs();

    private final Map<String, String> seasonPassDailyGranted = new ConcurrentHashMap<>();

    private final UserService userService;
    private final UserCurrencyService userCurrencyService;
    private final ForgeRateService forgeRateService;
    private final ForgeRateConverter forgeRateConverter;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getCurrency(UserSessionRequest req) {
        User user = requireValidSession(req);
        UserCurrency uc = ensureCurrencySafely(user.getId());
        grantSeasonPassDailyBonusIfEligible(uc);
        return Map.of("currency", userCurrencyService.buildCurrencyMap(uc));
    }

    @Override
    public Map<String, Object> getEventCurrencyDefs(UserSessionRequest req) {
        if (req == null || req.getUser() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required fields");
        }
        return Map.of("event_currency_defs", EVENT_CURRENCY_DEFS);
    }

    @Override
    public Map<String, Object> getForgeRates(UserSessionRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        if (StrUtil.isNotBlank(userId)) {
            List<ForgeRate> rows = forgeRateService.lambdaQuery()
                    .eq(ForgeRate::getUserId, userId)
                    .list();
            if (!rows.isEmpty()) {
                return Map.of("forge_rates", rows.stream().map(forgeRateConverter::toVo).toList());
            }
        }
        return Map.of("forge_rates", DEFAULT_FORGE_RATES);
    }

    @Override
    public Map<String, Object> redeemReward(RedeemRewardRequest req) {
        String userId = req != null ? StrUtil.nullToEmpty(req.getUser()) : "";
        String session = req != null ? StrUtil.nullToEmpty(req.getSession()) : "";
        String rewardId = req != null ? StrUtil.nullToEmpty(req.getId()) : "";
        User user = (StrUtil.isNotBlank(userId) && StrUtil.isNotBlank(session))
                ? userService.findByIdAndSession(userId, session)
                : null;
        log.info("redeem_reward: id={}, user={}, sessionValid={}", rewardId, userId, user != null);
        return Map.of("result", "ok");
    }

    @Override
    public Map<String, Object> getCurrencyDefs() {
        return Map.of("currency_defs", List.of());
    }

    @Override
    public Map<String, Object> getEventCurrency() {
        return Map.of("event_currency", List.of());
    }

    @Override
    public Map<String, Object> ackForgeRateReset() {
        ForgeRateVo ackVo = new ForgeRateVo("wax", 26L, 4L, 0.0, 0.0, 0L, 5L, true, true);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "ok");
        body.put("update_forge_rates", List.of(ackVo));
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> buyCandleWax(BuyCandleWaxRequest req) {
        if (req == null) {
            return forgeError("缺少参数", Map.of());
        }
        String userId = req.resolveUserId();
        String session = req.getSession();
        Object costObj = req.getCost();
        if (StrUtil.isBlank(userId) || StrUtil.isBlank(session) || costObj == null) {
            return forgeError("缺少参数", Map.of());
        }

        long costAmount;
        try {
            costAmount = Long.parseLong(String.valueOf(costObj));
        } catch (NumberFormatException ex) {
            return forgeError("无效的成本参数", Map.of());
        }
        if (costAmount <= 0L) {
            costAmount = 1L;
        }

        if (userService.findByIdAndSession(userId, session) == null) {
            return forgeError("无效的会话或用户不存在", Map.of());
        }

        UserCurrency uc = ensureCurrencySafely(userId);
        Map<String, Object> fullMap = req.toFullMap();
        String source = detectForgeSource(fullMap);
        String[] pair = FORGE_TARGETS.getOrDefault(source != null ? source : "wax", new String[]{"wax", "candles"});
        String spendField = pair[0];
        String gainField = pair[1];

        long wantN = parsePositiveLong(req.getCount(), 1L);
        long haveWax = getCurrencyField(uc, spendField);
        long per = Math.max(1L, costAmount);
        long forgeN = 1L;
        long charge;

        if (FORGE_ALL_AT_ONCE) {
            long afford = haveWax / per;
            forgeN = Math.min(wantN, afford);
            if (forgeN >= 1L) {
                charge = Math.min(haveWax, forgeN * per);
            } else if (haveWax >= 1L) {
                if ("cap".equals(FORGE_SHORTAGE_MODE)) {
                    forgeN = 1L;
                    charge = haveWax;
                } else if ("topup".equals(FORGE_SHORTAGE_MODE)) {
                    forgeN = wantN;
                    charge = per * wantN;
                } else {
                    return insufficientWaxResponse(uc, source, spendField, haveWax, costAmount);
                }
            } else {
                return insufficientWaxResponse(uc, source, spendField, haveWax, costAmount);
            }
        } else if (haveWax < per) {
            if ("cap".equals(FORGE_SHORTAGE_MODE)) {
                if (haveWax < 1L) {
                    return insufficientWaxResponse(uc, source, spendField, haveWax, costAmount);
                }
                charge = haveWax;
            } else if ("topup".equals(FORGE_SHORTAGE_MODE)) {
                charge = per;
            } else {
                return insufficientWaxResponse(uc, source, spendField, haveWax, costAmount);
            }
        } else {
            charge = per;
        }

        setCurrencyField(uc, spendField, haveWax - charge);
        setCurrencyField(uc, gainField, getCurrencyField(uc, gainField) + forgeN);
        uc.setUpdatedAt(LocalDateTime.now());
        userCurrencyService.updateById(uc);

        List<ForgeRateVo> updateRates = List.of();
        if ("wax".equals(spendField)) {
            ForgeRate rate = forgeRateService.lambdaQuery()
                    .eq(ForgeRate::getUserId, userId)
                    .eq(ForgeRate::getSourceType, "wax")
                    .one();
            if (rate == null) {
                rate = new ForgeRate();
                rate.setUserId(userId);
                rate.setSourceType("wax");
                rate.setCurrentTier(1L);
                rate.setCurrentLevel(1L);
                rate.setTierCompletion(0.0);
                rate.setLevelCompletion(0.0);
                rate.setLevelTierIndex(0L);
                rate.setLevelTierCount(5L);
                rate.setResetAcknowledged(true);
                rate.setEnabled(true);
                rate.setLastUpdated(LocalDateTime.now());
                forgeRateService.save(rate);
            } else {
                rate.setLastUpdated(LocalDateTime.now());
                forgeRateService.updateById(rate);
            }
            updateRates = List.of(forgeRateConverter.toVo(rate));
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "ok");
        body.put("currency", userCurrencyService.buildCurrencyMap(uc));
        body.put("update_forge_rates", updateRates);
        return body;
    }

    private User requireValidSession(UserSessionRequest req) {
        if (req == null || req.getUser() == null || req.getSession() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        User user = userService.findByIdAndSession(req.getUser(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session or user not found");
        }
        return user;
    }

    private UserCurrency ensureCurrencySafely(String userId) {
        try {
            return userCurrencyService.ensureUserCurrency(userId);
        } catch (DuplicateKeyException ex) {
            return userCurrencyService.lambdaQuery().eq(UserCurrency::getUserId, userId).one();
        }
    }

    private void grantSeasonPassDailyBonusIfEligible(UserCurrency uc) {
        if (uc == null || uc.getVip() == null || uc.getVip() <= 0L) {
            return;
        }
        String today = LocalDate.now(PACIFIC_ZONE).toString();
        String prev = seasonPassDailyGranted.get(uc.getUserId());
        if (today.equals(prev)) {
            return;
        }
        synchronized (seasonPassDailyGranted) {
            if (today.equals(seasonPassDailyGranted.get(uc.getUserId()))) {
                return;
            }
            long current = uc.getSeasonCandle() != null ? uc.getSeasonCandle() : 0L;
            uc.setSeasonCandle(current + 1L);
            uc.setUpdatedAt(LocalDateTime.now());
            userCurrencyService.updateById(uc);
            seasonPassDailyGranted.put(uc.getUserId(), today);
        }
    }

    private String detectForgeSource(Map<String, Object> data) {
        for (String key : SOURCE_HINT_KEYS) {
            if (!data.containsKey(key)) {
                continue;
            }
            Object val = data.get(key);
            if (val instanceof String str) {
                String v = str.trim().toLowerCase(Locale.ROOT);
                if (FORGE_TARGETS.containsKey(v)) {
                    return v;
                }
            } else if (val instanceof Number num && !(val instanceof Double) && !(val instanceof Float)) {
                int idx = num.intValue();
                if (idx >= 0 && idx < FORGE_SOURCE_ORDER.size()) {
                    return FORGE_SOURCE_ORDER.get(idx);
                }
            }
        }
        for (Object val : data.values()) {
            if (val instanceof String str) {
                String v = str.trim().toLowerCase(Locale.ROOT);
                if (FORGE_TARGETS.containsKey(v)) {
                    return v;
                }
            }
        }
        for (Object val : data.values()) {
            if (val instanceof String str) {
                String mapped = TARGET_TO_SOURCE.get(str.trim().toLowerCase(Locale.ROOT));
                if (mapped != null) {
                    return mapped;
                }
            }
        }
        return null;
    }

    private long getCurrencyField(UserCurrency uc, String field) {
        Long v = switch (field) {
            case "wax" -> uc.getWax();
            case "candles" -> uc.getCandles();
            case "heart_wax" -> uc.getHeartWax();
            case "heart" -> uc.getHeart();
            case "season_wax" -> uc.getSeasonWax();
            case "season_candle" -> uc.getSeasonCandle();
            case "season_wax_14" -> uc.getSeasonWax14();
            case "season_heart" -> uc.getSeasonHeart();
            case "prestige_wax" -> uc.getPrestigeWax();
            case "prestige_vip" -> uc.getPrestigeVip();
            case "prestige" -> uc.getPrestige();
            default -> 0L;
        };
        return v != null ? v : 0L;
    }

    private void setCurrencyField(UserCurrency uc, String field, long value) {
        switch (field) {
            case "wax" -> uc.setWax(value);
            case "candles" -> uc.setCandles(value);
            case "heart_wax" -> uc.setHeartWax(value);
            case "heart" -> uc.setHeart(value);
            case "season_wax" -> uc.setSeasonWax(value);
            case "season_candle" -> uc.setSeasonCandle(value);
            case "season_wax_14" -> uc.setSeasonWax14(value);
            case "season_heart" -> uc.setSeasonHeart(value);
            case "prestige_wax" -> uc.setPrestigeWax(value);
            case "prestige_vip" -> uc.setPrestigeVip(value);
            case "prestige" -> uc.setPrestige(value);
            default -> log.warn("未知货币字段: {}", field);
        }
    }

    private long parsePositiveLong(Object val, long defaultVal) {
        if (val == null) {
            return defaultVal;
        }
        try {
            long parsed = Long.parseLong(String.valueOf(val));
            return Math.max(1L, parsed);
        } catch (NumberFormatException ex) {
            return defaultVal;
        }
    }

    private Map<String, Object> forgeError(String message, Map<String, Object> currency) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "error");
        body.put("message", message);
        body.put("currency", currency);
        body.put("update_forge_rates", List.of());
        return body;
    }

    private Map<String, Object> insufficientWaxResponse(UserCurrency uc, String source, String spendField,
                                                      long haveWax, long costAmount) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", "error");
        body.put("message", "wax不足");
        body.put("code", "INSUFFICIENT_" + spendField.toUpperCase(Locale.ROOT));
        body.put("source_type", source != null ? source : "wax");
        body.put("current", haveWax);
        body.put("required", costAmount);
        body.put("current_wax", haveWax);
        body.put("required_wax", costAmount);
        body.put("currency", userCurrencyService.buildCurrencyMap(uc));
        body.put("update_forge_rates", List.of());
        return body;
    }

    private static List<Map<String, Object>> buildEventCurrencyDefs() {
        return List.of(
                eventCurrency("days_of_aurora", "global_aurora_ec_off", "UiMenuEventCurrencyAurora", "event_candle_days_of_aurora", null, ""),
                eventCurrency("days_of_bloom", "global_bloom", "UiMenuEventCurrencyBloom", "event_candle_days_of_bloom", 12, ""),
                eventCurrency("days_of_cafe", "global_cafe", "UiMenuEventCurrencyCafe", "event_candle_days_of_pastrycafe", null, ""),
                eventCurrency("days_of_color", "global_rainbow", "UiMenuEventCurrencyColor", "event_candle_days_of_color", 12, ""),
                eventCurrency("days_of_competition", "global_competition", "UiMenuEventCurrencyCompetition", "event_candle_days_of_competition", null, ""),
                eventCurrency("days_of_fashion", "global_fashion", "UiMenuEventCurrencyFashion", "event_candle_days_of_fashion", 30, ""),
                eventCurrency("days_of_feast", "global_feast", "UiMenuEventCurrencyFeast", "event_candle_days_of_feast", 16, ""),
                eventCurrency("days_of_fireworks", "global_fireworks", "UiMenuEventCurrencyFireworks", "event_candle_days_of_fireworks", null, ""),
                eventCurrency("days_of_fortune", "global_daysoffortune", "UiMenuEventCurrencyFortune", "event_candle_days_of_fortune", 30, ""),
                eventCurrency("days_of_love", "global_daysoflove", "UiMenuEventCurrencyLove", "event_candle_days_of_love", 20, ""),
                eventCurrency("days_of_mischief", "global_halloween", "UiMenuEventCurrencyMischief", "event_candle_days_of_mischief", 40, ""),
                eventCurrency("days_of_moonlight", "global_moonlight", "UiMenuEventCurrencyMoonlight", "event_candle_days_of_moonlight", 12, "global_daily_reset_time"),
                eventCurrency("days_of_music", "global_music", "UiMenuEventCurrencyMusic", "event_candle_days_of_music", 20, ""),
                eventCurrency("days_of_nature", "global_nature_2025", "UiMenuEventCurrencyNature", "event_candle_days_of_nature", 20, ""),
                eventCurrency("days_of_sky", "global_skyfest", "UiMenuEventCurrencySky", "event_candle_days_of_sky", 6, "")
        );
    }

    private static Map<String, Object> eventCurrency(String id, String eventName, String hudIcon,
                                                     String clientCurrency, Integer forgeCost, String resetEvent) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("event_name", eventName);
        map.put("name_string_key", "currency_type_event_candle");
        map.put("hud_icon", hudIcon);
        map.put("client_currency", clientCurrency);
        if (forgeCost != null) {
            map.put("forge_cost", forgeCost);
        }
        map.put("forge_rate_reset_event", resetEvent);
        map.put("purchasable", false);
        return map;
    }
}
