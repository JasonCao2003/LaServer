package com.laserver.api.util;

import cn.hutool.core.util.StrUtil;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 0.5.0 以下老客户端协议兼容层（对应 LaServer_PY 中的 legacy_client_compat.py）。
 */
public final class LegacyClientCompat {

    private static final int[] LEGACY_MAX_VERSION = {0, 5, 0};

    private static final List<Pattern> UA_PATTERNS = List.of(
            Pattern.compile("Sky[^/]*/(\\d+)\\.(\\d+)\\.(\\d+)"),
            Pattern.compile("/(\\d+)\\.(\\d+)\\.(\\d+)\\s*\\(")
    );

    public static final String MOTD_TITLE = "你知道吗？";
    public static final String MOTD_BODY = "在遇境的天上，有许多星星。这些星星来自先灵或你的友人，点亮他们吧！";
    public static final String TOS_URL = "https://www.thatgamecompany.com/terms-of-service/";
    public static final String PP_URL = "https://www.thatgamecompany.com/privacy-policy/";

    private LegacyClientCompat() {
    }

    public static int[] parseUaVersion(String userAgent) {
        if (StrUtil.isBlank(userAgent)) {
            return null;
        }
        for (Pattern pattern : UA_PATTERNS) {
            Matcher matcher = pattern.matcher(userAgent);
            if (matcher.find()) {
                try {
                    return new int[]{
                            Integer.parseInt(matcher.group(1)),
                            Integer.parseInt(matcher.group(2)),
                            Integer.parseInt(matcher.group(3))
                    };
                } catch (NumberFormatException ignored) {
                    // ignore malformed version
                }
            }
        }
        return null;
    }

    public static boolean isLegacyVersion(int[] version) {
        if (version == null || version.length < 3) {
            return false;
        }
        for (int i = 0; i < 3; i++) {
            if (version[i] < LEGACY_MAX_VERSION[i]) {
                return true;
            }
            if (version[i] > LEGACY_MAX_VERSION[i]) {
                return false;
            }
        }
        return false;
    }

    public static boolean isLegacyRequest(String userAgent) {
        return isLegacyVersion(parseUaVersion(userAgent));
    }

    public static boolean looksLikeLegacyCreate(String deviceName, String sig, String deviceKey, Object hashes) {
        if (StrUtil.isBlank(deviceName)) {
            return false;
        }
        boolean emptyHashes = hashes == null || (hashes instanceof List<?> list && list.isEmpty());
        return StrUtil.isBlank(sig) && StrUtil.isBlank(deviceKey) && emptyHashes;
    }

    public static boolean looksLikeLegacyLogin(String user, String device, String type) {
        return StrUtil.isBlank(user) && StrUtil.isNotBlank(device) && StrUtil.isBlank(type);
    }

    public static void fillLegacyResponseFields(Map<String, Object> body, String deviceIdentifier) {
        long now = System.currentTimeMillis() / 1000L;
        body.putIfAbsent("tos_url", TOS_URL);
        body.putIfAbsent("pp_url", PP_URL);
        body.putIfAbsent("external_links", List.of());
        body.putIfAbsent("player_badge_type", -1);
        body.putIfAbsent("motd_title", MOTD_TITLE);
        body.putIfAbsent("motd", MOTD_BODY);
        body.putIfAbsent("motd_timestamp", now);
        body.putIfAbsent("motd_version", 0);
        body.putIfAbsent("motd_buttons", List.of());
        body.putIfAbsent("motd_season_end", 0);
        if (StrUtil.isNotBlank(deviceIdentifier)) {
            body.put("device", deviceIdentifier);
        }
    }
}
