package com.laserver.api.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.quest.QuestCreateRequest;
import com.laserver.api.dto.quest.QuestNamesRequest;
import com.laserver.api.dto.quest.QuestUpdateRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.pojo.AchievementStat;
import com.laserver.api.pojo.PlayerQuest;
import com.laserver.api.pojo.QuestStat;
import com.laserver.api.pojo.SeasonQuestReward;
import com.laserver.api.pojo.User;
import com.laserver.api.pojo.UserCurrency;
import com.laserver.api.service.AchievementStatService;
import com.laserver.api.service.PlayerQuestService;
import com.laserver.api.service.QuestService;
import com.laserver.api.service.QuestStatService;
import com.laserver.api.service.SeasonQuestRewardService;
import com.laserver.api.service.UserCurrencyService;
import com.laserver.api.service.UserService;
import com.laserver.api.util.ConfigFileReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * 任务服务实现（迁移自 LaServer_PY service/quest/*）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestServiceImpl implements QuestService {

    private static final ZoneId PACIFIC_ZONE = ZoneId.of("America/Los_Angeles");
    private static final int SCHEDULE_WINDOW_PAST = 1;
    private static final int SCHEDULE_WINDOW_FUTURE = 6;
    private static final int SCHEDULE_PER_DAY = 4;

    private final UserService userService;
    private final PlayerQuestService playerQuestService;
    private final QuestStatService questStatService;
    private final AchievementStatService achievementStatService;
    private final SeasonQuestRewardService seasonQuestRewardService;
    private final UserCurrencyService userCurrencyService;
    private final ConfigFileReader configFileReader;

    @Override
    public Map<String, Object> checkForPreviousCompletion(QuestNamesRequest req) {
        List<String> questNames = req != null && req.getQuestNames() != null ? req.getQuestNames() : List.of();
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;

        Set<String> completedToday = new LinkedHashSet<>();
        Set<String> previouslyCompleted = new LinkedHashSet<>();
        if (StrUtil.isNotBlank(userId) && StrUtil.isNotBlank(session)
                && userService.findByIdAndSession(userId, session) != null) {
            String today = LocalDate.now().toString();
            for (SeasonQuestReward r : seasonQuestRewardService.lambdaQuery()
                    .eq(SeasonQuestReward::getUserId, userId)
                    .eq(SeasonQuestReward::getRewarded, true)
                    .list()) {
                previouslyCompleted.add(r.getDailyQuestDefId());
                if (today.equals(r.getDate())) {
                    completedToday.add(r.getDailyQuestDefId());
                }
            }
        }

        List<Map<String, Object>> results = new ArrayList<>(questNames.size());
        for (String name : questNames) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("completed_today", completedToday.contains(name));
            entry.put("previously_completed", previouslyCompleted.contains(name));
            entry.put("quest_name", name);
            results.add(entry);
        }
        return Map.of("results", results);
    }

    @Override
    public Map<String, Object> getPlayerQuests(UserSessionRequest req) {
        Map<String, List<Map<String, Object>>> buckets = new LinkedHashMap<>();
        buckets.put("inactive", new ArrayList<>());
        buckets.put("active", new ArrayList<>());
        buckets.put("failed", new ArrayList<>());
        buckets.put("succeeded", new ArrayList<>());
        buckets.put("collected", new ArrayList<>());
        buckets.put("canceled", new ArrayList<>());
        buckets.put("suspended", new ArrayList<>());

        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        if (StrUtil.isNotBlank(userId) && StrUtil.isNotBlank(session)
                && userService.findByIdAndSession(userId, session) != null) {
            for (PlayerQuest pq : playerQuestService.lambdaQuery().eq(PlayerQuest::getUserId, userId).list()) {
                String key = StrUtil.blankToDefault(pq.getQuestStatus(), "inactive").toLowerCase(Locale.ROOT);
                List<Map<String, Object>> bucket = buckets.get(key);
                if (bucket != null) {
                    bucket.add(toQuestMap(pq));
                }
            }
        }

        Map<String, Object> body = new LinkedHashMap<>(buckets);
        return body;
    }

    @Override
    public Map<String, Object> getPlayerQuestsByName(QuestNamesRequest req) {
        List<String> questNames = req != null && req.getQuestNames() != null ? req.getQuestNames() : List.of();
        Map<String, Map<String, Object>> results = new LinkedHashMap<>();
        for (String nm : questNames) {
            results.put(nm, emptyNamedQuest());
        }

        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        if (StrUtil.isNotBlank(userId) && StrUtil.isNotBlank(session) && !questNames.isEmpty()
                && userService.findByIdAndSession(userId, session) != null) {
            List<PlayerQuest> rows = playerQuestService.lambdaQuery()
                    .eq(PlayerQuest::getUserId, userId)
                    .in(PlayerQuest::getQuestName, questNames)
                    .list();
            Map<String, PlayerQuest> latest = new LinkedHashMap<>();
            for (PlayerQuest pq : rows) {
                PlayerQuest cur = latest.get(pq.getQuestName());
                long pqStart = pq.getStartTime() != null ? pq.getStartTime() : 0L;
                long curStart = cur != null && cur.getStartTime() != null ? cur.getStartTime() : 0L;
                if (cur == null || pqStart >= curStart) {
                    latest.put(pq.getQuestName(), pq);
                }
            }
            for (Map.Entry<String, PlayerQuest> entry : latest.entrySet()) {
                PlayerQuest pq = entry.getValue();
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("quest_id", pq.getQuestId());
                item.put("quest_name", pq.getQuestName());
                item.put("start_time", pq.getStartTime() != null ? pq.getStartTime() : 0L);
                item.put("stats", buildQuestStatsMap(pq.getQuestId(), true));
                item.put("status", StrUtil.blankToDefault(pq.getStatus(), StrUtil.nullToEmpty(pq.getQuestStatus())));
                results.put(entry.getKey(), item);
            }
        }
        return Map.of("results", results);
    }

    @Override
    public Map<String, Object> getQuestSchedule() {
        LocalDate pacificToday = LocalDate.now(PACIFIC_ZONE);
        List<String> todayPool = loadTodaySchedulePool();
        List<String> allDefs = new ArrayList<>(loadQuestDefsMap().keySet());

        List<Map<String, Object>> schedule = new ArrayList<>();
        for (int offset = -SCHEDULE_WINDOW_PAST; offset <= SCHEDULE_WINDOW_FUTURE; offset++) {
            LocalDate day = pacificToday.plusDays(offset);
            long epoch = day.atStartOfDay(PACIFIC_ZONE).toEpochSecond();
            List<String> dayQuests;
            if (offset == 0 && !todayPool.isEmpty()) {
                dayQuests = todayPool;
            } else if (!allDefs.isEmpty()) {
                List<String> shuffled = new ArrayList<>(allDefs);
                Collections.shuffle(shuffled, new Random(day.toString().hashCode()));
                dayQuests = shuffled.subList(0, Math.min(SCHEDULE_PER_DAY, shuffled.size()));
            } else {
                dayQuests = List.of();
            }
            for (String qid : dayQuests) {
                Map<String, Object> entry = new LinkedHashMap<>();
                entry.put("epoch", epoch);
                entry.put("quest_id", qid);
                schedule.add(entry);
            }
        }
        return Map.of("quest_schedule", schedule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> questCreate(QuestCreateRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())
                || StrUtil.isBlank(req.getQuestName())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("success", false, "error", "missing fields"));
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, Map.of("success", false, "error", "invalid session"));
        }

        long now = req.getCurrentTime() != null ? req.getCurrentTime() : (System.currentTimeMillis() / 1000L);
        String questName = req.getQuestName();
        JSONObject qdef = loadQuestDefsMap().get(questName);
        List<String> statTypes = extractStatTypes(qdef, questName);
        List<Integer> statVals = extractStatValues(qdef);
        String questGiver = qdef != null ? qdef.getStr("npc", "") : "";
        boolean isScheduled = qdef != null && qdef.get("scheduled_event") != null;

        String[] typeAndExpiry = resolveQuestTypeAndExpiry(questName, now);
        String questType = typeAndExpiry[0];
        long expiry = Long.parseLong(typeAndExpiry[1]);

        PlayerQuest existing = playerQuestService.lambdaQuery()
                .eq(PlayerQuest::getUserId, user.getId())
                .eq(PlayerQuest::getQuestName, questName)
                .ge(PlayerQuest::getExpiryTime, now)
                .in(PlayerQuest::getQuestStatus, List.of("active", "succeeded"))
                .orderByDesc(PlayerQuest::getStartTime)
                .last("LIMIT 1")
                .one();
        if (existing != null) {
            return buildQuestCreateResponse(existing, questType, questGiver, isScheduled,
                    buildQuestStatsMap(existing.getQuestId(), false));
        }

        String questId = IdUtil.randomUUID();
        PlayerQuest pq = new PlayerQuest();
        pq.setUserId(user.getId());
        pq.setQuestName(questName);
        pq.setQuestId(questId);
        pq.setQuestStatus("active");
        pq.setStartTime(now);
        pq.setExpiryTime(expiry);
        pq.setStatus("active");
        pq.setCreatedAt(LocalDateTime.now());
        playerQuestService.save(pq);

        List<Map<String, Object>> initStats = new ArrayList<>();
        List<Map<String, Object>> compReqs = new ArrayList<>();
        List<Map<String, Object>> targetValues = new ArrayList<>();
        for (int i = 0; i < statTypes.size(); i++) {
            String st = statTypes.get(i);
            long reqVal = i < statVals.size() ? statVals.get(i) : 1L;
            AchievementStat curStat = achievementStatService.lambdaQuery()
                    .eq(AchievementStat::getUserId, user.getId())
                    .eq(AchievementStat::getStatType, st)
                    .one();
            long baseline = curStat != null && curStat.getValue() != null ? curStat.getValue() : 0L;

            saveQuestStat(questId, st, "baseline", baseline);
            saveQuestStat(questId, st, "init_stats", baseline);
            saveQuestStat(questId, st, "completion_requirements", reqVal);
            saveQuestStat(questId, st, "target_values", baseline + reqVal);

            initStats.add(Map.of("stat_type", st, "value", baseline));
            compReqs.add(Map.of("stat_type", st, "value", reqVal));
            targetValues.add(Map.of("stat_type", st, "value", baseline + reqVal));
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("completion_requirements", compReqs);
        stats.put("init_stats", initStats);
        stats.put("target_values", targetValues);
        return buildQuestCreateResponse(pq, questType, questGiver, isScheduled, stats);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> questUpdate(QuestUpdateRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("success", false, "error", "missing fields"));
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, Map.of("success", false, "error", "invalid session"));
        }

        PlayerQuest pq = StrUtil.isNotBlank(req.getQuestId())
                ? playerQuestService.lambdaQuery()
                        .eq(PlayerQuest::getQuestId, req.getQuestId())
                        .eq(PlayerQuest::getUserId, user.getId())
                        .one()
                : null;

        if (Boolean.TRUE.equals(req.getCollect())) {
            UserCurrency cur = userCurrencyService.ensureUserCurrency(user.getId());
            long reward = resolveDailySeasonReward();
            cur.setSeasonCandle((cur.getSeasonCandle() != null ? cur.getSeasonCandle() : 0L) + reward);
            cur.setUpdatedAt(LocalDateTime.now());
            userCurrencyService.updateById(cur);

            if (pq != null) {
                pq.setQuestStatus("collected");
                pq.setStatus("collected");
                playerQuestService.updateById(pq);

                if (StrUtil.isNotBlank(pq.getQuestName())) {
                    String today = LocalDate.now().toString();
                    SeasonQuestReward sqr = seasonQuestRewardService.lambdaQuery()
                            .eq(SeasonQuestReward::getUserId, user.getId())
                            .eq(SeasonQuestReward::getDate, today)
                            .eq(SeasonQuestReward::getDailyQuestDefId, pq.getQuestName())
                            .one();
                    if (sqr != null) {
                        sqr.setRewarded(true);
                        seasonQuestRewardService.updateById(sqr);
                    }
                }
            }

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("success", true);
            body.put("status", "collected");
            body.put("rewards", Map.of(
                    "currency", Map.of("season_candle", reward),
                    "season_reward_id", Map.of("quest_season_reward", 1)
            ));
            body.put("fulfillment", Map.of("currency", userCurrencyService.buildCurrencyMap(cur)));
            body.put("purchase_fx", Map.of(
                    "currency_count", reward,
                    "currency_type", "season_candle",
                    "sound_id", 1
            ));
            body.put("fulfilled_types", List.of("currency"));
            return body;
        }

        String newStatus = StrUtil.blankToDefault(req.getStatus(), "active");
        if (pq != null) {
            pq.setQuestStatus(newStatus);
            pq.setStatus(newStatus);
            playerQuestService.updateById(pq);
        }
        return Map.of("status", newStatus, "success", true);
    }

    private Map<String, Object> toQuestMap(PlayerQuest pq) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("quest_name", pq.getQuestName());
        map.put("quest_id", pq.getQuestId());
        map.put("start_time", pq.getStartTime());
        map.put("expiry_time", pq.getExpiryTime());
        map.put("stats", buildQuestStatsMap(pq.getQuestId(), true));
        map.put("status", StrUtil.nullToEmpty(pq.getStatus()));
        return map;
    }

    private Map<String, Object> buildQuestStatsMap(String questId, boolean includeUpdated) {
        List<QuestStat> stats = questStatService.lambdaQuery().eq(QuestStat::getQuestId, questId).list();
        List<Map<String, Object>> initStats = new ArrayList<>();
        List<Map<String, Object>> compReqs = new ArrayList<>();
        List<Map<String, Object>> targetValues = new ArrayList<>();
        for (QuestStat s : stats) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("stat_type", s.getStatType());
            entry.put("value", s.getValue());
            switch (StrUtil.nullToEmpty(s.getStatCategory())) {
                case "init_stats" -> {
                    if (includeUpdated) {
                        if (StrUtil.isNotBlank(s.getUpdated())) {
                            entry.put("updated", s.getUpdated());
                        }
                        if (s.getUpdatedEpoch() != null) {
                            entry.put("updated_epoch", s.getUpdatedEpoch());
                        }
                    }
                    initStats.add(entry);
                }
                case "completion_requirements" -> compReqs.add(entry);
                case "target_values" -> targetValues.add(entry);
                default -> {
                    // skip baseline
                }
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("init_stats", initStats);
        result.put("completion_requirements", compReqs);
        result.put("target_values", targetValues);
        return result;
    }

    private Map<String, Object> emptyNamedQuest() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("quest_id", null);
        map.put("quest_name", "");
        map.put("start_time", 0L);
        map.put("stats", Map.of());
        map.put("status", "");
        return map;
    }

    private Map<String, Object> buildQuestCreateResponse(PlayerQuest pq, String questType, String questGiver,
                                                         boolean isScheduled, Map<String, Object> stats) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("expiry_time", pq.getExpiryTime());
        body.put("is_scheduled_quest", isScheduled);
        body.put("previously_completed", false);
        body.put("quest_giver", questGiver);
        body.put("quest_id", pq.getQuestId());
        body.put("quest_name", pq.getQuestName());
        body.put("quest_type", questType);
        body.put("start_time", pq.getStartTime());
        body.put("stats", stats);
        body.put("status", StrUtil.blankToDefault(pq.getStatus(), "active"));
        body.put("success", true);
        return body;
    }

    private void saveQuestStat(String questId, String statType, String category, long value) {
        QuestStat stat = new QuestStat();
        stat.setQuestId(questId);
        stat.setStatType(statType);
        stat.setStatCategory(category);
        stat.setValue(value);
        questStatService.save(stat);
    }

    private Map<String, JSONObject> loadQuestDefsMap() {
        Map<String, JSONObject> merged = new LinkedHashMap<>();
        JSONObject obj = configFileReader.readJsonObject("quest.json");
        if (obj == null) {
            return merged;
        }
        JSONArray arr = obj.getJSONArray("get_quest_defs");
        if (arr == null) {
            return merged;
        }
        for (int i = 0; i < arr.size(); i++) {
            JSONObject q = arr.getJSONObject(i);
            if (q != null && StrUtil.isNotBlank(q.getStr("id"))) {
                merged.put(q.getStr("id"), q);
            }
        }
        return merged;
    }

    private List<String> extractStatTypes(JSONObject qdef, String questName) {
        if (qdef != null && qdef.getJSONArray("completion_stats_types") != null) {
            JSONArray arr = qdef.getJSONArray("completion_stats_types");
            if (!arr.isEmpty()) {
                List<String> list = new ArrayList<>(arr.size());
                for (int i = 0; i < arr.size(); i++) {
                    list.add(arr.getStr(i));
                }
                return list;
            }
        }
        return List.of(questName + "_count");
    }

    private List<Integer> extractStatValues(JSONObject qdef) {
        if (qdef != null && qdef.getJSONArray("completion_stats_values") != null) {
            JSONArray arr = qdef.getJSONArray("completion_stats_values");
            if (!arr.isEmpty()) {
                List<Integer> list = new ArrayList<>(arr.size());
                for (int i = 0; i < arr.size(); i++) {
                    list.add(arr.getInt(i, 1));
                }
                return list;
            }
        }
        return List.of(1);
    }

    private String[] resolveQuestTypeAndExpiry(String questName, long now) {
        JSONObject gc = configFileReader.readJsonObject("game_control.json");
        if (gc != null) {
            JSONObject dq = gc.getJSONObject("daily_quests");
            JSONObject season = dq != null ? dq.getJSONObject("season") : null;
            JSONArray pool = season != null ? season.getJSONArray("pool") : null;
            if (pool != null) {
                for (int i = 0; i < pool.size(); i++) {
                    JSONObject item = pool.getJSONObject(i);
                    if (item != null && questName.equals(item.getStr("daily_quest_def_id"))) {
                        long end = gc.getJSONObject("season") != null
                                ? gc.getJSONObject("season").getLong("end_time", 0L) : 0L;
                        if (end > now) {
                            return new String[]{"season", String.valueOf(end)};
                        }
                    }
                }
            }
        }
        LocalDate pacificDate = Instant.ofEpochSecond(now).atZone(PACIFIC_ZONE).toLocalDate();
        long expiry = pacificDate.plusDays(1).atStartOfDay(PACIFIC_ZONE).toEpochSecond() - 1L;
        return new String[]{"daily", String.valueOf(expiry)};
    }

    private List<String> loadTodaySchedulePool() {
        JSONObject gc = configFileReader.readJsonObject("game_control.json");
        JSONObject dq = gc != null ? gc.getJSONObject("daily_quests") : null;
        if (dq == null) {
            return List.of();
        }
        Set<String> ids = new LinkedHashSet<>();
        collectQuestIds(dq.getJSONArray("season"), ids);
        collectQuestIds(dq.getJSONArray("normal"), ids);
        return new ArrayList<>(ids);
    }

    private void collectQuestIds(JSONArray arr, Set<String> out) {
        if (arr == null) {
            return;
        }
        for (int i = 0; i < arr.size(); i++) {
            JSONObject q = arr.getJSONObject(i);
            if (q != null && StrUtil.isNotBlank(q.getStr("daily_quest_def_id"))) {
                out.add(q.getStr("daily_quest_def_id"));
            }
        }
    }

    private long resolveDailySeasonReward() {
        JSONObject gc = configFileReader.readJsonObject("game_control.json");
        JSONObject dq = gc != null ? gc.getJSONObject("daily_quests") : null;
        if (dq != null && dq.get("reward_season_candle") != null) {
            return dq.getLong("reward_season_candle", 1L);
        }
        return 1L;
    }
}
