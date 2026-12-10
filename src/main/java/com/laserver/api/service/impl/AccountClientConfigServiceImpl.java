package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.config.DeviceCapabilitiesLookupRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.pojo.StarTagDef;
import com.laserver.api.pojo.StarTagLink;
import com.laserver.api.pojo.Survey;
import com.laserver.api.pojo.User;
import com.laserver.api.pojo.UserSurvey;
import com.laserver.api.pojo.Version;
import com.laserver.api.pojo.VideoDefinition;
import com.laserver.api.pojo.VideoSchedule;
import com.laserver.api.service.AccountClientConfigService;
import com.laserver.api.service.StarTagDefService;
import com.laserver.api.service.StarTagLinkService;
import com.laserver.api.service.SurveyService;
import com.laserver.api.service.UserService;
import com.laserver.api.service.UserSurveyService;
import com.laserver.api.service.VersionService;
import com.laserver.api.service.VideoDefinitionService;
import com.laserver.api.service.VideoScheduleService;
import com.laserver.api.util.ConfigFileReader;
import com.laserver.api.util.LegacyClientCompat;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 客户端配置与基础数据服务实现（迁移自 LaServer_PY account 客户端配置相关接口）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountClientConfigServiceImpl implements AccountClientConfigService {

    private static final Pattern BUILD_VERSION_PATTERN = Pattern.compile("/[\\d.]*\\.(\\d+)");
    private static final Pattern SEASON_NUM_PATTERN = Pattern.compile("^season_0*(\\d+)(?:_.*)?$");
    private static final Pattern ACTIVITY_PATTERN = Pattern.compile(
            "^(?:spiritshopitem\\w*|visiting_?vendor\\w*|skyfest\\w*|aurora\\w*|ap18_ritual\\w*"
                    + "|feast\\w*|te_ep\\w*|fireworks\\w*|nature_geyser\\w*|days?_of_\\w+|days?_\\w+"
                    + "|global_(?!daily_reset\\b)\\w+)",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern KEEP_EVENT_PATTERN = Pattern.compile(
            "^(?:season_0*\\d+(?:_|$)|quest_ap|ap\\d+_fetch)",
            Pattern.CASE_INSENSITIVE
    );
    private static final long NEVER_OFFSET = 9999999999L;
    private static final long DEFAULT_BASE_TIME = 1587366000L;
    private static final List<String> TCANDLE_TYPES = List.of("tcandles1", "tcandles2", "tcandle_master");
    private static final List<String> TCANDLE_REALMS = List.of("prairie", "rain", "sunset", "dusk", "night");

    private static final Map<String, Object> STATIC_VARS = buildStaticVars();

    private final UserService userService;
    private final VersionService versionService;
    private final SurveyService surveyService;
    private final UserSurveyService userSurveyService;
    private final StarTagDefService starTagDefService;
    private final StarTagLinkService starTagLinkService;
    private final VideoDefinitionService videoDefinitionService;
    private final VideoScheduleService videoScheduleService;
    private final ConfigFileReader configFileReader;

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> getMotd() {
        JSONObject cfg = configFileReader.readJsonObject("motd_config.json");
        long now = System.currentTimeMillis() / 1000L;
        if (cfg != null) {
            Map<String, Object> data = new LinkedHashMap<>((Map<String, Object>) (Map<?, ?>) cfg);
            String tsMode = StrUtil.toStringOrNull(data.remove("motd_timestamp_mode"));
            if (!"fixed".equals(tsMode) || data.get("motd_timestamp") == null) {
                data.put("motd_timestamp", now);
            }
            if (!data.containsKey("motd_season_start")) {
                data.put("motd_season_start", data.getOrDefault("motd_timestamp", now));
            }
            if (!data.containsKey("motd_season_end")) {
                long start = ((Number) data.get("motd_season_start")).longValue();
                data.put("motd_season_end", start + 30L * 86400L);
            }
            return data;
        }

        String defaultGroupUrl = "http://qm.qq.com/cgi-bin/qm/qr?_wv=1027&k=VVgZau4gHBEj9G7TZQl9Pps-nxSHcz0A"
                + "&authKey=32QRrrHhG4WBAvmogZGKGWP9TxkDiwpDyT%2BOCqX9Hs%2Fz8XWB2QxEN1LOQ1W3%2BwZu"
                + "&noverify=0&group_code=142395438";
        List<Map<String, String>> buttons = List.of(
                Map.of("url", defaultGroupUrl, "img", "Icon_instagram"),
                Map.of("url", defaultGroupUrl, "img", "Icon_facebook"),
                Map.of("url", defaultGroupUrl, "img", "Icon_twitter"),
                Map.of("url", defaultGroupUrl, "img", "Icon_discord")
        );

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("motd", "\n光之所向，是最美的遇见\n请相信\n天空王国的温暖万物会\n如约而至\n下次，我们\n不见不散");
        body.put("motd_title", "欢迎来到光·遇的世界");
        body.put("motd_timestamp", now);
        body.put("motd_version", 137688);
        body.put("motd_buttons", buttons);
        body.put("motd_season_end", 2558736000L);
        return body;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> lookupDeviceCapabilities(DeviceCapabilitiesLookupRequest req) {
        String userId = req != null ? req.getUser() : null;
        if (req != null && StrUtil.isNotBlank(req.getDeviceDesc())) {
            updateDeviceDescIfValid(userId, req.getDeviceDesc());
        }

        if (StrUtil.isNotBlank(userId)) {
            User user = userService.getById(userId);
            if (user == null) {
                throw new ApiException(HttpStatus.NOT_FOUND, Map.of(
                        "error", "User not found",
                        "message", "用户不存在"
                ));
            }
            checkUserAccessForLookup(user);
        }

        long hashId = UUID.randomUUID().getMostSignificantBits() & 0xFFFFFFFFL;
        return Map.of("device_capabilities", Map.of(
                "gpu_rating", 10003,
                "hash_id", hashId
        ));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getLatestBuildVersion(HttpServletRequest request) {
        long clientBuild = 0L;
        String ua = StrUtil.nullToEmpty(request.getHeader("User-Agent"));
        Matcher matcher = BUILD_VERSION_PATTERN.matcher(ua);
        if (matcher.find()) {
            try {
                clientBuild = Long.parseLong(matcher.group(1));
            } catch (NumberFormatException ignored) {
                // ignore
            }
        }

        Version latest = versionService.lambdaQuery()
                .orderByDesc(Version::getId)
                .last("LIMIT 1")
                .one();
        if (latest == null) {
            latest = new Version();
            latest.setVersion(clientBuild);
            versionService.save(latest);
        }

        long currentDbVersion = latest.getVersion() != null ? latest.getVersion() : 0L;
        long versionToReturn = Math.max(currentDbVersion, clientBuild);
        if (clientBuild > currentDbVersion) {
            latest.setVersion(clientBuild);
            versionService.updateById(latest);
        }

        Map<String, Object> tos = new LinkedHashMap<>();
        tos.put("version", 4);
        tos.put("tos_url", "");
        tos.put("pp_url", "");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("latest_build_version", versionToReturn);
        body.put("min_gpu_rating", 540);
        body.put("maintenance_mode", false);
        body.put("maintenance_msg", "");
        body.put("app_store_uri", "");
        body.put("tos", tos);
        body.put("cs_enabled", true);
        body.put("cs_db_enabled", false);
        body.put("country_code", "CN");
        return body;
    }

    @Override
    public Map<String, Object> getVars() {
        return Map.of("vars", STATIC_VARS);
    }

    @Override
    public Map<String, Object> supportHasReply(UserSessionRequest req, HttpServletRequest request) {
        boolean hasRequiredHeaders = StrUtil.isNotBlank(request.getHeader("Host"))
                && StrUtil.isNotBlank(request.getHeader("User-Agent"));
        if (hasRequiredHeaders) {
            String userId = req != null ? req.getUser() : null;
            String session = req != null ? req.getSession() : null;
            if (userId == null || session == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, Map.of());
            }
        }
        return Map.of("result", "ok", "has_reply", false);
    }

    @Override
    public Map<String, Object> getQuestionnaires(UserSessionRequest req) {
        if (req == null || req.getUser() == null || req.getSession() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("result", "missing_parameters"));
        }
        if (userService.findByIdAndSession(req.getUser(), req.getSession()) == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, Map.of("result", "invalid_session"));
        }
        return Map.of("result", "ok");
    }

    @Override
    public Map<String, Object> getSurveys(UserSessionRequest req) {
        User user = requireValidSession(req);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        List<Survey> activeSurveys = surveyService.lambdaQuery()
                .eq(Survey::getIsActive, true)
                .le(Survey::getStartDate, now)
                .ge(Survey::getEndDate, now)
                .list();

        Set<Long> completedSurveyIds = userSurveyService.lambdaQuery()
                .eq(UserSurvey::getUserId, user.getId())
                .eq(UserSurvey::getCompleted, true)
                .list()
                .stream()
                .map(UserSurvey::getSurveyId)
                .collect(Collectors.toSet());

        List<Map<String, Object>> surveys = new ArrayList<>();
        for (Survey survey : activeSurveys) {
            if (!completedSurveyIds.contains(survey.getId())) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("id", survey.getId());
                item.put("title", survey.getTitle());
                item.put("description", survey.getDescription());
                item.put("type", survey.getSurveyType());
                item.put("start_date", survey.getStartDate() != null ? survey.getStartDate().toString() : null);
                item.put("end_date", survey.getEndDate() != null ? survey.getEndDate().toString() : null);
                surveys.add(item);
            }
        }
        return Map.of("surveys", surveys);
    }

    @Override
    public Map<String, Object> getStarTags(UserSessionRequest req) {
        User user = requireValidSession(req);

        List<Map<String, Object>> tagDefs = starTagDefService.list().stream()
                .map(this::toStarTagDefMap)
                .toList();

        List<Map<String, Object>> tagLinks = starTagLinkService.lambdaQuery()
                .eq(StarTagLink::getUserId, user.getId())
                .list()
                .stream()
                .map(this::toStarTagLinkMap)
                .toList();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("get_star_tag_defs", tagDefs);
        body.put("star_tag_links", tagLinks);
        return body;
    }

    @Override
    public Map<String, Object> getEventSchedule(HttpServletRequest request) {
        int[] ver = LegacyClientCompat.parseUaVersion(request.getHeader("User-Agent"));
        boolean useV26 = ver != null && (ver[0] > 0 || (ver[0] == 0 && ver[1] >= 26));

        String schedFile = useV26
                ? (configFileReader.exists("event_schedule_high.json") ? "event_schedule_high.json" : "event_schedule.json")
                : (configFileReader.exists("event_schedule_low.json") ? "event_schedule_low.json" : "event_schedule.json");

        JSONObject root = configFileReader.readJsonObject(schedFile);
        JSONObject es = root != null ? root.getJSONObject("event_schedule") : null;
        long baseTime = es != null ? es.getLong("base_time", DEFAULT_BASE_TIME) : DEFAULT_BASE_TIME;
        long validUntil = es != null ? es.getLong("valid_until", 2147483648L) : 2147483648L;
        List<Map<String, Object>> events = extractEventList(es);

        JSONObject gameControl = configFileReader.readJsonObject("game_control.json");
        applyTcandles(events, baseTime, gameControl);
        applyDynamicTiming(events, baseTime, gameControl);
        closeAllEventsIfDisabled(events, gameControl);

        if (configFileReader.exists("no_season")) {
            List<Map<String, Object>> nonSeason = events.stream()
                    .filter(e -> !StrUtil.nullToEmpty(StrUtil.toStringOrNull(e.get("name"))).toLowerCase().contains("season"))
                    .toList();
            if (nonSeason.isEmpty()) {
                return Map.of();
            }
            events = nonSeason;
        }

        Map<String, Object> schedule = new LinkedHashMap<>();
        schedule.put("base_time", baseTime);
        schedule.put("events", events);
        if (useV26) {
            long now = System.currentTimeMillis() / 1000L;
            schedule.put("server_time", now);
            schedule.put("valid_until", now + 1800L);
        } else {
            schedule.put("valid_until", validUntil);
        }
        return Map.of("event_schedule", schedule);
    }

    @Override
    public Map<String, Object> getQuestionnaireGroups() {
        return Map.of("get_questionnaire_groups", List.of());
    }

    @Override
    public String getMapDefs() {
        String raw = configFileReader.readRawString("map.json");
        return raw != null ? raw : "{}";
    }

    @Override
    public Map<String, Object> getVideoDefs(UserSessionRequest req) {
        requireValidSession(req);

        List<Map<String, Object>> defs = videoDefinitionService.list().stream()
                .map(this::toVideoDefMap)
                .toList();

        List<Map<String, Object>> schedules = videoScheduleService.list().stream()
                .map(this::toVideoScheduleMap)
                .toList();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("video_defs", defs);
        body.put("video_schedule", schedules);
        return body;
    }

    @Override
    public String getRadianceSpawnDefs() {
        String raw = configFileReader.readRawString("radiance_spawn.json");
        return raw != null ? raw : "{}";
    }

    @Override
    public Map<String, Object> uploadRemoteConfig(UserSessionRequest req) {
        if (req == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of(
                    "result", "error",
                    "message", "请求体不能为空"
            ));
        }
        if (req.getUser() == null || req.getSession() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of(
                    "result", "error",
                    "message", "缺少必需参数: user, session"
            ));
        }
        User user = userService.findByIdAndSession(req.getUser(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, Map.of(
                    "result", "error",
                    "message", "无效的会话或用户不存在"
            ));
        }
        if (Long.valueOf(1L).equals(user.getIsBanned())) {
            long now = System.currentTimeMillis() / 1000L;
            long banEndTime = user.getBanEndTime() != null ? user.getBanEndTime() : 0L;
            if (banEndTime == 0L || now < banEndTime) {
                throw new ApiException(HttpStatus.FORBIDDEN, Map.of(
                        "result", "banned",
                        "message", "账号已被封禁"
                ));
            }
        }
        log.info("用户 {} 上传了远程配置文件", user.getId());
        return Map.of("result", "ok");
    }

    @Override
    public Map<String, Object> translate() {
        return Map.of("result", "ok");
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

    private void updateDeviceDescIfValid(String userId, String deviceDescRaw) {
        try {
            JSONObject desc = JSONUtil.parseObj(deviceDescRaw);
            String brand = desc.getStr("brand", "");
            String model = desc.getStr("model", "");
            if (StrUtil.isBlank(brand) || StrUtil.isBlank(model) || StrUtil.isBlank(userId)) {
                return;
            }
            User user = userService.getById(userId);
            if (user == null) {
                return;
            }
            String deviceName = StrUtil.subPre(brand + " " + model, 255);
            user.setDeviceName(deviceName);
            user.setDevice(deviceName);
            user.setDeviceModel(StrUtil.subPre(model, 100));
            userService.updateById(user);
        } catch (Exception ex) {
            log.debug("解析 device_desc 失败: {}", ex.getMessage());
        }
    }

    private void checkUserAccessForLookup(User user) {
        if (Long.valueOf(1L).equals(user.getIsBanned())) {
            long currentTime = System.currentTimeMillis() / 1000L;
            long banEndTime = user.getBanEndTime() != null ? user.getBanEndTime() : 0L;
            if (banEndTime == 0L || currentTime < banEndTime) {
                Map<String, Object> banInfo = new LinkedHashMap<>();
                banInfo.put("user_id", user.getId());
                banInfo.put("end_date", banEndTime);
                banInfo.put("type", "account");
                if (banEndTime > 0L) {
                    long remaining = banEndTime - currentTime;
                    banInfo.put("remaining_seconds", remaining);
                    banInfo.put("remaining_days", remaining / 86400L);
                }
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("baninfo", banInfo);
                body.put("user", user.getId());
                body.put("end_date", banEndTime);
                body.put("message", "账号已被封禁");
                throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, body);
            }
            user.setIsBanned(0L);
            user.setBanDuration(0L);
            user.setBanStartTime(0L);
            user.setBanEndTime(0L);
            userService.updateById(user);
        }

        if (Long.valueOf(0L).equals(user.getIsAuthorized())) {
            Map<String, Object> banInfo = new LinkedHashMap<>();
            banInfo.put("user_id", user.getId());
            banInfo.put("end_date", 0L);
            banInfo.put("type", "unauthorized");
            banInfo.put("message", "账号尚未授权，请联系管理员");

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("baninfo", banInfo);
            body.put("user", user.getId());
            body.put("end_date", 0L);
            body.put("message", "账号未授权");
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, body);
        }
    }

    private Map<String, Object> toStarTagDefMap(StarTagDef def) {
        Object batches;
        try {
            batches = StrUtil.isNotBlank(def.getBatches()) ? JSONUtil.parseArray(def.getBatches()) : List.of();
        } catch (Exception ex) {
            batches = List.of();
        }
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", def.getName());
        map.put("sku", def.getSku());
        map.put("part", def.getPart());
        map.put("consumable_name", def.getConsumableName());
        map.put("group_name", def.getGroupName());
        map.put("batches", batches);
        map.put("can_link_with", def.getCanLinkWith());
        return map;
    }

    private Map<String, Object> toStarTagLinkMap(StarTagLink link) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("tag_name", link.getTagName());
        map.put("linked_item", link.getLinkedItem());
        map.put("linked_at", link.getLinkedAt());
        return map;
    }

    private Map<String, Object> toVideoDefMap(VideoDefinition def) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", def.getName());
        map.put("duration", def.getDuration());
        map.put("location", def.getLocation());
        map.put("subtitle_base", def.getSubtitleBase());
        map.put("has_translations", def.getHasTranslations());
        return map;
    }

    private Map<String, Object> toVideoScheduleMap(VideoSchedule schedule) {
        Object playlist;
        try {
            playlist = StrUtil.isNotBlank(schedule.getPlaylist()) ? JSONUtil.parseArray(schedule.getPlaylist()) : List.of();
        } catch (Exception ex) {
            playlist = List.of();
        }
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("channel", schedule.getChannel());
        map.put("event", schedule.getEvent());
        map.put("preshow_seconds", schedule.getPreshowSeconds());
        map.put("playlist", playlist);
        map.put("loop", schedule.getLoop());
        map.put("gap_seconds", schedule.getGapSeconds());
        map.put("postshow_seconds", schedule.getPostshowSeconds());
        map.put("silence_please", schedule.getSilencePlease());
        return map;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> extractEventList(JSONObject es) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (es == null) {
            return result;
        }
        JSONArray arr = es.getJSONArray("events");
        if (arr == null) {
            return result;
        }
        for (int i = 0; i < arr.size(); i++) {
            JSONObject item = arr.getJSONObject(i);
            if (item != null) {
                result.add(new LinkedHashMap<>((Map<String, Object>) (Map<?, ?>) item));
            }
        }
        return result;
    }

    private void applyTcandles(List<Map<String, Object>> events, long baseTime, JSONObject gc) {
        if (gc == null) {
            return;
        }
        JSONObject tc = gc.getJSONObject("tcandles");
        boolean masterOff = tc != null && !tc.getBool("enabled", true);
        Set<String> existingNames = events.stream()
                .map(e -> StrUtil.toStringOrNull(e.get("name")))
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        for (String realm : TCANDLE_REALMS) {
            for (String type : TCANDLE_TYPES) {
                String nm = "event_" + realm + "_" + type;
                if (existingNames.add(nm)) {
                    Map<String, Object> ev = new LinkedHashMap<>();
                    ev.put("name", nm);
                    ev.put("when", List.of(NEVER_OFFSET));
                    ev.put("duration", "1440");
                    events.add(ev);
                }
            }
        }

        long nowOff = (System.currentTimeMillis() / 1000L) - baseTime;
        long midnightOff = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toEpochSecond() - baseTime;
        String today = LocalDate.now().toString();

        Map<String, List<Map<String, Object>>> byGroup = new LinkedHashMap<>();
        byGroup.put("candles", new ArrayList<>());
        byGroup.put("tcandle_master", new ArrayList<>());
        for (Map<String, Object> ev : events) {
            String gk = tcandleGroupOf(StrUtil.toStringOrNull(ev.get("name")));
            if (gk != null) {
                byGroup.get(gk).add(ev);
            }
        }

        JSONObject groupsObj = tc != null ? tc.getJSONObject("groups") : null;
        for (Map.Entry<String, List<Map<String, Object>>> entry : byGroup.entrySet()) {
            String gk = entry.getKey();
            List<Map<String, Object>> members = entry.getValue();
            if (members.isEmpty()) {
                continue;
            }
            JSONObject gCfg = groupsObj != null ? groupsObj.getJSONObject(gk) : null;
            boolean allEnable = gCfg != null && gCfg.getBool("all_enable", false);
            boolean auto = gCfg != null && gCfg.getBool("auto", false);
            int autoCount = gCfg != null ? gCfg.getInt("auto_count", 2) : 2;
            long durSec = gCfg != null ? gCfg.getLong("duration_seconds", 86400L) : 86400L;
            String durMin = String.valueOf(Math.max(1L, durSec / 60L));

            List<String> sortedNames = members.stream()
                    .map(e -> StrUtil.nullToEmpty(StrUtil.toStringOrNull(e.get("name"))))
                    .sorted()
                    .toList();

            Set<String> enabled = new LinkedHashSet<>();
            long enableOff = nowOff;
            String useDur = durMin;
            if (!masterOff && allEnable) {
                enabled.addAll(sortedNames);
                enableOff = nowOff - 60L;
            } else if (!masterOff && auto) {
                int cnt = Math.min(autoCount, sortedNames.size());
                List<String> pool = new ArrayList<>(sortedNames);
                Collections.shuffle(pool, new Random((today + ":" + gk).hashCode()));
                enabled.addAll(pool.subList(0, Math.max(0, cnt)));
                enableOff = midnightOff;
                useDur = "1440";
            }

            for (Map<String, Object> ev : members) {
                if (enabled.contains(StrUtil.toStringOrNull(ev.get("name")))) {
                    ev.put("when", List.of(enableOff));
                    ev.put("duration", useDur);
                } else {
                    ev.put("when", List.of(NEVER_OFFSET));
                }
            }
        }
    }

    private void applyDynamicTiming(List<Map<String, Object>> events, long baseTime, JSONObject gc) {
        Integer curSeason = null;
        if (gc != null && gc.getJSONObject("season") != null) {
            curSeason = gc.getJSONObject("season").getInt("current_season");
        }
        long day = 86400L;
        long midnightOff = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toEpochSecond() - baseTime;
        List<Long> seasonWhen = List.of(midnightOff - 7L * day);
        String seasonDur = "99999999";

        boolean foundSeason = false;
        boolean foundEverStarted = false;
        for (Map<String, Object> ev : events) {
            String name = StrUtil.nullToEmpty(StrUtil.toStringOrNull(ev.get("name")));
            Integer snum = parseSeasonNum(name);
            boolean isCurMain = curSeason != null
                    && (name.equals(String.format("season_%02d", curSeason)) || name.equals("season_" + curSeason));
            boolean isEverMarker = snum != null && (name.contains("_ever_started") || name.contains("_ever_completed"));

            if ("global_daily_reset_time".equals(name)) {
                ev.put("when", List.of(midnightOff - day, midnightOff, midnightOff + day));
                ev.put("duration", "1440");
            } else if (isEverMarker) {
                if (curSeason != null && snum.intValue() == curSeason.intValue()) {
                    ev.put("when", List.of(0L));
                    ev.put("duration", "99999999");
                    if (name.contains("_ever_started")) {
                        foundEverStarted = true;
                    }
                } else {
                    ev.put("when", List.of(NEVER_OFFSET));
                    ev.put("duration", "0");
                }
            } else if (isCurMain) {
                ev.put("when", seasonWhen);
                ev.put("duration", seasonDur);
                foundSeason = true;
            } else if (snum != null && curSeason != null && snum.intValue() == curSeason.intValue()
                    && (name.contains("_end") || name.contains("_survey"))) {
                ev.put("when", List.of(NEVER_OFFSET));
                ev.put("duration", "0");
            } else if (snum != null && (curSeason == null || snum.intValue() != curSeason.intValue())) {
                ev.put("when", List.of(NEVER_OFFSET));
                ev.put("duration", "0");
            }
        }

        if (curSeason != null && !foundSeason) {
            Map<String, Object> ev = new LinkedHashMap<>();
            ev.put("name", String.format("season_%02d", curSeason));
            ev.put("when", seasonWhen);
            ev.put("duration", seasonDur);
            events.add(ev);
        }
        if (curSeason != null && !foundEverStarted) {
            Map<String, Object> ev = new LinkedHashMap<>();
            ev.put("name", String.format("season_%02d_ever_started", curSeason));
            ev.put("when", List.of(0L));
            ev.put("duration", "99999999");
            events.add(ev);
        }
    }

    private void closeAllEventsIfDisabled(List<Map<String, Object>> events, JSONObject gc) {
        if (gc == null || gc.getJSONObject("events") == null || gc.getJSONObject("events").getBool("enabled", true)) {
            return;
        }
        for (Map<String, Object> ev : events) {
            String name = StrUtil.nullToEmpty(StrUtil.toStringOrNull(ev.get("name")));
            if ("global_daily_reset_time".equals(name)
                    || KEEP_EVENT_PATTERN.matcher(name).find()
                    || tcandleGroupOf(name) != null
                    || !ACTIVITY_PATTERN.matcher(name).find()) {
                continue;
            }
            ev.put("when", List.of(NEVER_OFFSET));
            ev.put("duration", "0");
        }
    }

    private String tcandleGroupOf(String name) {
        if (StrUtil.isBlank(name)) {
            return null;
        }
        if (name.endsWith("_tcandles1") || name.endsWith("_tcandles2")) {
            return "candles";
        }
        if (name.endsWith("_tcandle_master")) {
            return "tcandle_master";
        }
        return null;
    }

    private Integer parseSeasonNum(String name) {
        Matcher m = SEASON_NUM_PATTERN.matcher(StrUtil.nullToEmpty(name));
        if (!m.find()) {
            return null;
        }
        try {
            return Integer.parseInt(m.group(1));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static Map<String, Object> buildStaticVars() {
        Map<String, Object> vars = new LinkedHashMap<>();
        vars.put("ab_mainstreet_balance", 0);
        vars.put("ab_mainstreet_enabled", 1);
        vars.put("afk_time", 120);
        vars.put("analytics_charge_interval", 2);
        vars.put("analytics_ping_distance", 10);
        vars.put("analytics_ping_interval", 30);
        vars.put("aurora_apple_music_url", "https://apple.co/Sky-Concert-In-The-Light");
        vars.put("beta_mode", 1);
        vars.put("c_max_friend_pages", 10);
        vars.put("candle_forge_cost", 500);
        vars.put("carl", "65223f0f-6c7e-492e-b89c-f47909925dee");
        vars.put("chat_server_enabled", 1);
        vars.put("collectible_dup_interval_sec", 7200);
        vars.put("collectible_dup_wax_reward", 0);
        vars.put("dailyquestgiver", "41f54dba-4778-4b89-9c8a-14d4adb3dc68");
        vars.put("diving_time", 60);
        vars.put("emote_favorites_show_delay", 225);
        vars.put("enable_afk_wax_pickups", 0);
        vars.put("enable_autoskip_cutscenes", 1);
        vars.put("enable_buddy_requests", 1);
        vars.put("enable_constellation_rev_ce", 1);
        vars.put("enable_constellation_revisions", 1);
        vars.put("enable_constellation_ui_scroll", 1);
        vars.put("enable_diminishing_returns", 1);
        vars.put("enable_dragon_distraction", 1);
        vars.put("enable_dragon_hot_potato", 1);
        vars.put("enable_emote_favorites", 1);
        vars.put("enable_emote_favorites_tutorial", 1);
        vars.put("enable_facebook_shrine", 1);
        vars.put("enable_feed_comments", 1);
        vars.put("enable_feed_comments_toggle", 1);
        vars.put("enable_feed_curated_refresh", 1);
        vars.put("enable_feed_follow", 1);
        vars.put("enable_feed_new_ui", 1);
        vars.put("enable_feed_peek_over_shoulder", 1);
        vars.put("enable_feed_shrine_auto_open", 1);
        vars.put("enable_feed_superlike", 1);
        vars.put("enable_feed_type_indicator", 1);
        vars.put("enable_friend_soft_delete", 1);
        vars.put("enable_inbox", 1);
        vars.put("enable_instagram_shrine", 1);
        vars.put("enable_joint_damage_system", 1);
        vars.put("enable_map_menu", 1);
        vars.put("enable_map_shrines", 1);
        vars.put("enable_placeables_in_memory", 1);
        vars.put("enable_recording_candle", 1);
        vars.put("enable_resource_sync", 1);
        vars.put("enable_stage", 1);
        vars.put("enable_stage_placement_count", 1);
        vars.put("enable_stage_prairie_hub", 1);
        vars.put("enable_stage_tgc_office", 1);
        vars.put("enable_stage_void_space_trial", 1);
        vars.put("enable_stage_volume_mode", 1);
        vars.put("enable_star_nfc", 1);
        vars.put("enable_starboard_display", 1);
        vars.put("enable_storm_end_death_march", 1);
        vars.put("enable_superlike_multi_reward", 1);
        vars.put("enable_tgui_chatlog", 1);
        vars.put("enable_tgui_statecounter", 1);
        vars.put("enable_twitter_shrine", 1);
        vars.put("enable_web_remote", 1);
        vars.put("enable_web_remote_other", 1);
        vars.put("enable_web_remote_ps4", 1);
        vars.put("enable_web_remote_switch", 1);
        vars.put("feed_translation_enabled", 1);
        vars.put("flightmode_revisions_controls", 1);
        vars.put("flightmode_revisions_ui", 1);
        vars.put("full_afk_time", 600);
        vars.put("gift_heart_wax_count", 5);
        vars.put("gift_min_level_required", "RainEnd");
        vars.put("gift_wax_count", 5);
        vars.put("heart_forge_cost", 300);
        vars.put("install_license_enabled", 1);
        vars.put("level_storm", 1);
        vars.put("mainstreet_spirit_dailies", 1);
        vars.put("metaloop", 1);
        vars.put("minimum_gpu_rating", 540);
        vars.put("onboarding_mainstreet_00", 1);
        vars.put("past_collectibles_enabled", 1);
        vars.put("pickup_interval_sec", 79200);
        vars.put("prestige_forge_cost", 4);
        vars.put("push_notifications_enabled", 1);
        vars.put("realquest_use_backend", 1);
        vars.put("season_candle_forge_cost", 6);
        vars.put("serendipity_match", 1);
        vars.put("shared_space_grid_resolution", 6);
        vars.put("shop_enabled", 1);
        vars.put("snorkel_diving_time_add", 15);
        vars.put("stage_claim_time", 300);
        vars.put("system_achievements", 1);
        vars.put("test_dawn_revamp_01", 1);
        vars.put("translation_enabled", 1);
        vars.put("websocket_enabled", 1);
        vars.put("welcome", "7b4f7a67-0b62-4868-bdec-5ac00fcac09d");
        return Collections.unmodifiableMap(vars);
    }
}
