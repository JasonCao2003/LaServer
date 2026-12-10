package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import com.laserver.api.dto.achievement.SetAchievementStatsRequest;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.pojo.Achievement;
import com.laserver.api.pojo.AchievementDef;
import com.laserver.api.pojo.AchievementStat;
import com.laserver.api.pojo.PlayerQuest;
import com.laserver.api.pojo.QuestStat;
import com.laserver.api.pojo.User;
import com.laserver.api.service.AccountAchievementService;
import com.laserver.api.service.AchievementDefService;
import com.laserver.api.service.AchievementService;
import com.laserver.api.service.AchievementStatService;
import com.laserver.api.service.PlayerQuestService;
import com.laserver.api.service.QuestStatService;
import com.laserver.api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 账号成就与统计服务实现（对应 LaServer_PY account/*achievement*）。
 */
@Service
@RequiredArgsConstructor
public class AccountAchievementServiceImpl implements AccountAchievementService {

    private final UserService userService;
    private final AchievementService achievementService;
    private final AchievementDefService achievementDefService;
    private final AchievementStatService achievementStatService;
    private final PlayerQuestService playerQuestService;
    private final QuestStatService questStatService;

    @Override
    public Map<String, Object> getAchievementStatsTracking(UserSessionRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required fields");
        }
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("type", "visit_night_vase_count");
        entry.put("value", 40000000000L);
        entry.put("update", 1692419146L);
        return Map.of("achievement_stats", List.of(entry));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> setAchievementStats(SetAchievementStatsRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())
                || req.getAchievementStats() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        User user = requireUser(req.resolveUserId(), req.getSession());
        String userId = user.getId();
        long now = System.currentTimeMillis() / 1000L;
        Set<String> updatedTypes = new HashSet<>();

        for (SetAchievementStatsRequest.AchievementStatItem item : req.getAchievementStats()) {
            if (item == null || StrUtil.isBlank(item.getType())) {
                continue;
            }
            Long value = coerceValue(item.getValue());
            if (value == null) {
                continue;
            }
            String statType = item.getType();
            updatedTypes.add(statType);

            AchievementStat existing = achievementStatService.lambdaQuery()
                    .eq(AchievementStat::getUserId, userId)
                    .eq(AchievementStat::getStatType, statType)
                    .one();
            if (existing != null) {
                existing.setValue(value);
                existing.setUpdatedAt(now);
                achievementStatService.updateById(existing);
            } else {
                AchievementStat stat = new AchievementStat();
                stat.setUserId(userId);
                stat.setStatType(statType);
                stat.setValue(value);
                stat.setUpdatedAt(now);
                achievementStatService.save(stat);
            }
        }

        advanceQuests(userId, updatedTypes, now);

        List<AchievementStat> allStats = achievementStatService.lambdaQuery()
                .eq(AchievementStat::getUserId, userId)
                .orderByAsc(AchievementStat::getStatType)
                .list();

        return Map.of("achievement_stats", toStatList(allStats));
    }

    @Override
    public Map<String, Object> getAchievements(UserSessionRequest req) {
        User user = requireStrictSession(req);
        List<Achievement> rows = achievementService.lambdaQuery()
                .eq(Achievement::getUserId, user.getId())
                .orderByDesc(Achievement::getUnlockedAt)
                .list();

        List<Map<String, Object>> list = new ArrayList<>(rows.size());
        for (Achievement a : rows) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", a.getAchievementId());
            m.put("name", a.getAchievementName());
            m.put("description", a.getAchievementDescription());
            m.put("unlocked_at", a.getUnlockedAt());
            m.put("progress", a.getProgress());
            m.put("completed", a.getCompleted());
            list.add(m);
        }
        return Map.of("achievements", list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getAchievementStats(UserSessionRequest req) {
        User user = requireStrictSession(req);
        String userId = user.getId();

        List<AchievementStat> stats = achievementStatService.lambdaQuery()
                .eq(AchievementStat::getUserId, userId)
                .list();
        if (stats.isEmpty()) {
            long now = System.currentTimeMillis() / 1000L;
            List<AchievementStat> defaults = List.of(
                    buildStat(userId, "world_quest_prairie_laugh_count", 40000000000L, now),
                    buildStat(userId, "spirit_cold_count", 40000000000L, now)
            );
            achievementStatService.saveBatch(defaults);
            stats = achievementStatService.lambdaQuery()
                    .eq(AchievementStat::getUserId, userId)
                    .list();
        }
        return Map.of("achievement_stats", toStatList(stats));
    }

    @Override
    public Map<String, Object> getAchievementDefs(UserSessionRequest req) {
        requireStrictSession(req);
        List<AchievementDef> defs = achievementDefService.lambdaQuery()
                .eq(AchievementDef::getIsActive, true)
                .list();

        List<Map<String, Object>> list = new ArrayList<>(defs.size());
        for (AchievementDef d : defs) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", d.getAchievementId());
            m.put("name", d.getName());
            m.put("description", d.getDescription());
            m.put("icon_url", d.getIconUrl());
            m.put("category", d.getCategory());
            m.put("points", d.getPoints());
            m.put("is_secret", d.getIsSecret());
            list.add(m);
        }
        return Map.of("achievement_defs", list);
    }

    private void advanceQuests(String userId, Set<String> updatedTypes, long now) {
        if (updatedTypes.isEmpty()) {
            return;
        }
        List<PlayerQuest> activeQuests = playerQuestService.lambdaQuery()
                .eq(PlayerQuest::getUserId, userId)
                .eq(PlayerQuest::getQuestStatus, "active")
                .list();
        for (PlayerQuest pq : activeQuests) {
            List<QuestStat> stats = questStatService.lambdaQuery()
                    .eq(QuestStat::getQuestId, pq.getQuestId())
                    .list();
            Map<String, Long> reqs = new LinkedHashMap<>();
            Map<String, Long> baselines = new HashMap<>();
            Map<String, QuestStat> initStats = new HashMap<>();
            for (QuestStat s : stats) {
                if ("completion_requirements".equals(s.getStatCategory())) {
                    reqs.put(s.getStatType(), s.getValue() != null ? s.getValue() : 0L);
                } else if ("baseline".equals(s.getStatCategory())) {
                    baselines.put(s.getStatType(), s.getValue() != null ? s.getValue() : 0L);
                } else if ("init_stats".equals(s.getStatCategory())) {
                    initStats.put(s.getStatType(), s);
                }
            }
            if (reqs.isEmpty()) {
                continue;
            }
            boolean intersects = reqs.keySet().stream().anyMatch(updatedTypes::contains);
            if (!intersects) {
                continue;
            }

            boolean allDone = true;
            for (Map.Entry<String, Long> entry : reqs.entrySet()) {
                String statType = entry.getKey();
                long reqVal = entry.getValue();
                AchievementStat cur = achievementStatService.lambdaQuery()
                        .eq(AchievementStat::getUserId, userId)
                        .eq(AchievementStat::getStatType, statType)
                        .one();
                long curVal = cur != null && cur.getValue() != null ? cur.getValue() : 0L;
                long base = baselines.getOrDefault(statType, 0L);
                long progress = Math.max(0L, curVal - base);

                QuestStat init = initStats.get(statType);
                if (init != null) {
                    init.setValue(progress);
                    init.setUpdatedEpoch(now);
                    questStatService.updateById(init);
                }
                if (progress < reqVal) {
                    allDone = false;
                }
            }
            if (allDone) {
                pq.setQuestStatus("succeeded");
                pq.setStatus("succeeded");
                playerQuestService.updateById(pq);
            }
        }
    }

    private User requireStrictSession(UserSessionRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        return requireUser(req.resolveUserId(), req.getSession());
    }

    private User requireUser(String userId, String session) {
        User user = userService.findByIdAndSession(userId, session);
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session or user not found");
        }
        return user;
    }

    private static AchievementStat buildStat(String userId, String statType, long value, long now) {
        AchievementStat stat = new AchievementStat();
        stat.setUserId(userId);
        stat.setStatType(statType);
        stat.setValue(value);
        stat.setUpdatedAt(now);
        return stat;
    }

    private static List<Map<String, Object>> toStatList(List<AchievementStat> stats) {
        List<Map<String, Object>> list = new ArrayList<>(stats.size());
        for (AchievementStat s : stats) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("type", s.getStatType());
            m.put("value", s.getValue());
            m.put("update", s.getUpdatedAt());
            list.add(m);
        }
        return list;
    }

    private static Long coerceValue(Object raw) {
        if (raw == null || raw instanceof Boolean) {
            return null;
        }
        if (raw instanceof Number n) {
            return n.longValue();
        }
        if (raw instanceof String s) {
            try {
                return Double.valueOf(s.trim()).longValue();
            } catch (NumberFormatException ex) {
                return null;
            }
        }
        return null;
    }
}
