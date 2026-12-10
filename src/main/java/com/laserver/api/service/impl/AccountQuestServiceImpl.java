package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.economy.ForgeRateVo;
import com.laserver.api.dto.quest.ClaimWorldQuestRequest;
import com.laserver.api.dto.quest.SeasonQuestActionRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.converter.ForgeRateConverter;
import com.laserver.api.pojo.ForgeRate;
import com.laserver.api.pojo.SeasonQuest;
import com.laserver.api.pojo.SeasonQuestReward;
import com.laserver.api.pojo.SeasonUnlock;
import com.laserver.api.pojo.User;
import com.laserver.api.pojo.UserCurrency;
import com.laserver.api.service.AccountQuestService;
import com.laserver.api.service.ForgeRateService;
import com.laserver.api.service.SeasonQuestRewardService;
import com.laserver.api.service.SeasonQuestService;
import com.laserver.api.service.SeasonUnlockService;
import com.laserver.api.service.UserCurrencyService;
import com.laserver.api.service.UserService;
import com.laserver.api.util.ConfigFileReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 账号任务与季节进度服务实现（迁移自 LaServer_PY account 季节/任务接口）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountQuestServiceImpl implements AccountQuestService {

    private static final List<String> FORGE_SOURCE_TYPES = List.of(
            "wax", "color_yellow_wax", "color_white_wax", "color_red_wax",
            "color_magenta_wax", "color_green_wax", "color_cyan_wax",
            "color_blue_wax", "color_black_wax"
    );

    private final UserService userService;
    private final UserCurrencyService userCurrencyService;
    private final ForgeRateService forgeRateService;
    private final ForgeRateConverter forgeRateConverter;
    private final SeasonUnlockService seasonUnlockService;
    private final SeasonQuestService seasonQuestService;
    private final SeasonQuestRewardService seasonQuestRewardService;
    private final ConfigFileReader configFileReader;

    @Override
    public Map<String, Object> getDailyQuests() {
        return Map.of("daily_quests", List.of());
    }

    @Override
    public Map<String, Object> getWeeklyQuests() {
        return Map.of("weekly_quests", List.of());
    }

    @Override
    public Map<String, Object> getSeasonQuestsV2() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("season_quests", List.of());
        body.put("has_season_quests_rewards", List.of());
        return body;
    }

    @Override
    public Map<String, Object> getSeasonPassDefs() {
        return Map.of("season_pass_defs", List.of());
    }

    @Override
    public String getQuestDefs() {
        String raw = configFileReader.readRawString("quest.json");
        return raw != null ? raw : "{\"get_quest_defs\":[]}";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> seasonFinalize(UserSessionRequest req) {
        if (configFileReader.exists("season_finalize_disabled")) {
            return Map.of();
        }
        User user = requireStrictSession(req);
        UserCurrency currency = userCurrencyService.ensureUserCurrency(user.getId());

        List<ForgeRate> forgeRates = new ArrayList<>();
        for (String sourceType : FORGE_SOURCE_TYPES) {
            ForgeRate rate = forgeRateService.lambdaQuery()
                    .eq(ForgeRate::getUserId, user.getId())
                    .eq(ForgeRate::getSourceType, sourceType)
                    .one();
            if (rate == null) {
                rate = buildDefaultForgeRate(user.getId(), sourceType);
                forgeRateService.save(rate);
            }
            forgeRates.add(rate);
        }

        JSONObject gc = configFileReader.readJsonObject("game_control.json");
        JSONObject seasonCfg = gc != null ? gc.getJSONObject("season") : null;
        int currentSeason = seasonCfg != null ? seasonCfg.getInt("current_season", 28) : 28;
        String seasonUnlockName = seasonCfg != null
                ? StrUtil.blankToDefault(seasonCfg.getStr("season_unlock_name"), "season_finish_" + currentSeason)
                : "season_finish_" + currentSeason;
        int convertRatio = seasonCfg != null ? Math.max(1, seasonCfg.getInt("convert_ratio", 1)) : 1;
        boolean seasonEnded = isSeasonEnded(seasonCfg);

        SeasonUnlock seasonUnlock = seasonUnlockService.lambdaQuery()
                .eq(SeasonUnlock::getUserId, user.getId())
                .eq(SeasonUnlock::getName, seasonUnlockName)
                .one();

        if (!seasonEnded && seasonUnlock != null) {
            seasonUnlockService.removeById(seasonUnlock.getId());
            seasonUnlock = null;
        }

        boolean firstTime = seasonEnded && seasonUnlock == null;
        if (firstTime) {
            long leftoverSc = currency.getSeasonCandle() != null ? currency.getSeasonCandle() : 0L;
            if (leftoverSc > 0L) {
                currency.setCandles((currency.getCandles() != null ? currency.getCandles() : 0L) + leftoverSc * convertRatio);
            }
            currency.setSeasonCandle(0L);
            currency.setSeasonHeart(0L);
            currency.setSeasonWax(0L);
            currency.setUpdatedAt(LocalDateTime.now());
            userCurrencyService.updateById(currency);

            seasonUnlock = new SeasonUnlock();
            seasonUnlock.setUserId(user.getId());
            seasonUnlock.setUnlockType("season");
            seasonUnlock.setName(seasonUnlockName);
            seasonUnlock.setCreatedAt(0L);
            seasonUnlock.setAck(false);
            seasonUnlock.setUpdatedAt(LocalDateTime.now());
            seasonUnlockService.save(seasonUnlock);
        }

        List<ForgeRateVo> updateForgeRates = forgeRates.stream().map(forgeRateConverter::toVo).toList();
        List<Map<String, Object>> updateUnlocks = new ArrayList<>();
        if (firstTime) {
            Map<String, Object> u = new LinkedHashMap<>();
            u.put("type", seasonUnlock.getUnlockType());
            u.put("name", seasonUnlock.getName());
            u.put("created_at", seasonUnlock.getCreatedAt());
            u.put("ack", false);
            updateUnlocks.add(u);
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("result", firstTime ? List.of("season_" + currentSeason) : List.of());
        body.put("currency", userCurrencyService.buildCurrencyMap(currency));
        body.put("update_forge_rates", updateForgeRates);
        body.put("update_unlocks", updateUnlocks);
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> seasonStart(UserSessionRequest req) {
        if (configFileReader.exists("season_start_disabled")) {
            return Map.of();
        }
        User user = requireStrictSession(req);
        JSONObject gc = configFileReader.readJsonObject("game_control.json");
        int currentSeason = (gc != null && gc.getJSONObject("season") != null)
                ? gc.getJSONObject("season").getInt("current_season", 28)
                : 28;
        String startMark = "season_start_" + currentSeason;

        boolean firstOpen = false;
        SeasonUnlock existing = seasonUnlockService.lambdaQuery()
                .eq(SeasonUnlock::getUserId, user.getId())
                .eq(SeasonUnlock::getName, startMark)
                .one();
        if (existing == null) {
            firstOpen = true;
            SeasonUnlock mark = new SeasonUnlock();
            mark.setUserId(user.getId());
            mark.setUnlockType("season_start");
            mark.setName(startMark);
            mark.setCreatedAt(0L);
            mark.setAck(true);
            mark.setUpdatedAt(LocalDateTime.now());
            seasonUnlockService.save(mark);
        }
        return Map.of("result", firstOpen ? List.of("season_" + currentSeason) : List.of());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> activateSeasonQuest(SeasonQuestActionRequest req) {
        User user = requireStrictSession(req);
        if (StrUtil.isBlank(req.getQuestId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing quest_id");
        }
        String today = LocalDate.now().toString();
        String questId = req.getQuestId();

        SeasonQuest quest = seasonQuestService.lambdaQuery()
                .eq(SeasonQuest::getUserId, user.getId())
                .eq(SeasonQuest::getDate, today)
                .eq(SeasonQuest::getDailyQuestDefId, questId)
                .one();
        if (quest == null) {
            quest = new SeasonQuest();
            quest.setUserId(user.getId());
            quest.setDate(today);
            quest.setDailyQuestDefId(questId);
            quest.setStatType(questId + "_count");
            quest.setStartValue(0.0);
            quest.setActivated(true);
            quest.setCreatedAt(LocalDateTime.now());
            seasonQuestService.save(quest);
        } else {
            quest.setActivated(true);
            quest.setStartValue(0.0);
            seasonQuestService.updateById(quest);
        }

        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("activated", true);
        entry.put("quest_id", questId);
        entry.put("start_value", 0.0);
        return Map.of("season_quest_activated", List.of(entry));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> claimSeasonQuestReward(SeasonQuestActionRequest req) {
        User user = requireStrictSession(req);
        if (StrUtil.isBlank(req.getQuestId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing quest_id");
        }
        String today = LocalDate.now().toString();
        String questId = req.getQuestId();
        boolean inSeason = isTruthy(req.getInSeason());

        UserCurrency cur = userCurrencyService.ensureUserCurrency(user.getId());
        SeasonQuestReward reward = seasonQuestRewardService.lambdaQuery()
                .eq(SeasonQuestReward::getUserId, user.getId())
                .eq(SeasonQuestReward::getDate, today)
                .eq(SeasonQuestReward::getDailyQuestDefId, questId)
                .one();
        boolean alreadyRewarded = reward != null && Boolean.TRUE.equals(reward.getRewarded());
        if (reward == null) {
            reward = new SeasonQuestReward();
            reward.setUserId(user.getId());
            reward.setDate(today);
            reward.setDailyQuestDefId(questId);
            reward.setRewarded(true);
            reward.setCreatedAt(LocalDateTime.now());
            seasonQuestRewardService.save(reward);
        } else if (!alreadyRewarded) {
            reward.setRewarded(true);
            seasonQuestRewardService.updateById(reward);
        }

        if (!alreadyRewarded) {
            long rewardAmount = resolveSeasonQuestRewardAmount(inSeason);
            if (inSeason) {
                cur.setSeasonCandle((cur.getSeasonCandle() != null ? cur.getSeasonCandle() : 0L) + rewardAmount);
            } else {
                cur.setCandles((cur.getCandles() != null ? cur.getCandles() : 0L) + rewardAmount);
            }
            cur.setUpdatedAt(LocalDateTime.now());
            userCurrencyService.updateById(cur);
        }

        List<Map<String, Object>> hasRewards = seasonQuestRewardService.lambdaQuery()
                .eq(SeasonQuestReward::getUserId, user.getId())
                .eq(SeasonQuestReward::getDate, today)
                .list()
                .stream()
                .map(r -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("daily_quest_def_id", r.getDailyQuestDefId());
                    m.put("date", r.getDate());
                    m.put("rewarded", Boolean.TRUE.equals(r.getRewarded()));
                    return m;
                })
                .toList();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("currency", userCurrencyService.buildCurrencyMap(cur));
        body.put("has_season_quests_rewards", hasRewards);
        body.put("season_quest_claim_result", "ok");
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getSeasonQuests(UserSessionRequest req) {
        User user = requireStrictSession(req);
        String today = LocalDate.now().toString();
        List<Map<String, String>> pool = loadDailyQuestPool();
        Set<String> poolIds = new LinkedHashSet<>();
        pool.forEach(p -> poolIds.add(p.get("daily_quest_def_id")));

        List<SeasonQuest> existing = seasonQuestService.lambdaQuery()
                .eq(SeasonQuest::getUserId, user.getId())
                .eq(SeasonQuest::getDate, today)
                .list();
        Set<String> existingIds = new LinkedHashSet<>();
        existing.forEach(e -> existingIds.add(e.getDailyQuestDefId()));

        if (!existingIds.equals(poolIds)) {
            for (SeasonQuest e : existing) {
                if (!poolIds.contains(e.getDailyQuestDefId())) {
                    seasonQuestService.removeById(e.getId());
                }
            }
            for (SeasonQuestReward r : seasonQuestRewardService.lambdaQuery()
                    .eq(SeasonQuestReward::getUserId, user.getId())
                    .eq(SeasonQuestReward::getDate, today)
                    .list()) {
                if (!poolIds.contains(r.getDailyQuestDefId())) {
                    seasonQuestRewardService.removeById(r.getId());
                }
            }
            for (Map<String, String> q : pool) {
                String qid = q.get("daily_quest_def_id");
                if (!existingIds.contains(qid)) {
                    SeasonQuest sq = new SeasonQuest();
                    sq.setUserId(user.getId());
                    sq.setDate(today);
                    sq.setDailyQuestDefId(qid);
                    sq.setStatType(q.get("stat_type"));
                    sq.setStartValue(-1.0);
                    sq.setActivated(false);
                    sq.setCreatedAt(LocalDateTime.now());
                    seasonQuestService.save(sq);

                    SeasonQuestReward sqr = new SeasonQuestReward();
                    sqr.setUserId(user.getId());
                    sqr.setDate(today);
                    sqr.setDailyQuestDefId(qid);
                    sqr.setRewarded(false);
                    sqr.setCreatedAt(LocalDateTime.now());
                    seasonQuestRewardService.save(sqr);
                }
            }
        }

        List<Map<String, Object>> questsList = seasonQuestService.lambdaQuery()
                .eq(SeasonQuest::getUserId, user.getId())
                .eq(SeasonQuest::getDate, today)
                .list()
                .stream()
                .map(q -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("date", q.getDate());
                    m.put("daily_quest_def_id", q.getDailyQuestDefId());
                    m.put("stat_type", q.getStatType());
                    m.put("start_value", q.getStartValue());
                    m.put("activated", Boolean.TRUE.equals(q.getActivated()));
                    return m;
                })
                .toList();

        List<Map<String, Object>> rewardsList = seasonQuestRewardService.lambdaQuery()
                .eq(SeasonQuestReward::getUserId, user.getId())
                .eq(SeasonQuestReward::getDate, today)
                .list()
                .stream()
                .map(r -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("date", r.getDate());
                    m.put("daily_quest_def_id", r.getDailyQuestDefId());
                    m.put("rewarded", Boolean.TRUE.equals(r.getRewarded()));
                    return m;
                })
                .toList();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("season_quests", questsList);
        body.put("has_season_quests_rewards", rewardsList);
        return body;
    }

    @Override
    public Map<String, Object> getAccountWorldQuests(UserSessionRequest req) {
        requireStrictSession(req);
        return Map.of("set_world_quests", List.of());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> claimQuestReward(ClaimWorldQuestRequest req) {
        User user = requireStrictSession(req);
        UserCurrency cur = userCurrencyService.ensureUserCurrency(user.getId());

        double pct = req.getBonusPercent() != null ? req.getBonusPercent() : 0.0;
        long bonusAmount = 15L + Math.round(pct * 20.0);
        long bonusWaxAmount = bonusAmount;

        cur.setCandles((cur.getCandles() != null ? cur.getCandles() : 0L) + bonusAmount);
        cur.setWax((cur.getWax() != null ? cur.getWax() : 0L) + bonusWaxAmount);
        cur.setUpdatedAt(LocalDateTime.now());
        userCurrencyService.updateById(cur);

        Map<String, Object> updateWorldQuest = new LinkedHashMap<>();
        updateWorldQuest.put("cooldown_over_time", (System.currentTimeMillis() / 1000L) + 86400L);
        updateWorldQuest.put("ever_completed", true);
        updateWorldQuest.put("world_quest_def_id", StrUtil.nullToEmpty(req.getName()));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("bonus_amount", bonusAmount);
        body.put("bonus_wax_amount", bonusWaxAmount);
        body.put("currency", Map.of("candles", cur.getCandles(), "wax", cur.getWax()));
        body.put("result", "ok");
        body.put("update_forge_rates", List.of());
        body.put("update_world_quest", updateWorldQuest);
        return body;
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

    private ForgeRate buildDefaultForgeRate(String userId, String sourceType) {
        ForgeRate r = new ForgeRate();
        r.setUserId(userId);
        r.setSourceType(sourceType);
        r.setTierCompletion(0.0);
        r.setLevelCompletion(0.0);
        r.setLevelTierIndex(0L);
        r.setEnabled(true);
        r.setLastUpdated(LocalDateTime.now());
        switch (sourceType) {
            case "wax" -> {
                r.setCurrentTier(26L);
                r.setCurrentLevel(4L);
                r.setLevelTierCount(5L);
                r.setResetAcknowledged(true);
            }
            case "color_yellow_wax", "color_magenta_wax", "color_cyan_wax" -> {
                r.setCurrentTier(4L);
                r.setCurrentLevel(1L);
                r.setLevelTierCount(3L);
                r.setResetAcknowledged(false);
            }
            case "color_white_wax", "color_black_wax" -> {
                r.setCurrentTier(2L);
                r.setCurrentLevel(1L);
                r.setLevelTierCount(1L);
                r.setResetAcknowledged(false);
            }
            default -> {
                r.setCurrentTier(5L);
                r.setCurrentLevel(1L);
                r.setLevelTierCount(4L);
                r.setResetAcknowledged(false);
            }
        }
        return r;
    }

    private boolean isSeasonEnded(JSONObject seasonCfg) {
        if (seasonCfg == null) {
            return false;
        }
        if (seasonCfg.getBool("force_end", false)) {
            return true;
        }
        long endTime = seasonCfg.getLong("end_time", 0L);
        long now = System.currentTimeMillis() / 1000L;
        return endTime > 0L && now >= endTime;
    }

    private long resolveSeasonQuestRewardAmount(boolean inSeason) {
        JSONObject gc = configFileReader.readJsonObject("game_control.json");
        JSONObject sq = gc != null ? gc.getJSONObject("season_quests") : null;
        if (sq == null) {
            return 1L;
        }
        return inSeason
                ? sq.getLong("reward_season_candle", 1L)
                : sq.getLong("reward_candle", 1L);
    }

    private List<Map<String, String>> loadDailyQuestPool() {
        JSONObject gc = configFileReader.readJsonObject("game_control.json");
        JSONObject dq = gc != null ? gc.getJSONObject("daily_quests") : null;
        List<Map<String, String>> pool = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        if (dq != null) {
            appendPoolEntries(dq.getJSONArray("season"), seen, pool);
            appendPoolEntries(dq.getJSONArray("normal"), seen, pool);
        }
        return pool;
    }

    private void appendPoolEntries(JSONArray arr, Set<String> seen, List<Map<String, String>> out) {
        if (arr == null) {
            return;
        }
        for (int i = 0; i < arr.size(); i++) {
            JSONObject q = arr.getJSONObject(i);
            if (q == null) {
                continue;
            }
            String qid = q.getStr("daily_quest_def_id");
            if (StrUtil.isBlank(qid) || !seen.add(qid)) {
                continue;
            }
            String statType = StrUtil.blankToDefault(q.getStr("stat_type"), qid + "_count");
            out.add(Map.of("daily_quest_def_id", qid, "stat_type", statType));
        }
    }

    private boolean isTruthy(Object val) {
        if (val == null) {
            return false;
        }
        if (val instanceof Boolean b) {
            return b;
        }
        if (val instanceof Number n) {
            return n.intValue() != 0;
        }
        String s = String.valueOf(val).trim();
        return "1".equals(s) || "true".equalsIgnoreCase(s);
    }
}
