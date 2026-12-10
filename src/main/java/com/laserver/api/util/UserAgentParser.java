package com.laserver.api.util;

import cn.hutool.core.util.StrUtil;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * User-Agent 设备信息解析器（对应 LaServer_PY 中的 parse_user_agent）。
 */
public final class UserAgentParser {

    private static final Pattern IOS_VERSION_PATTERN = Pattern.compile("iphone os (\\d+_\\d+)");
    private static final Pattern ANDROID_VERSION_PATTERN = Pattern.compile("android (\\d+(?:\\.\\d+)*)");

    private static final List<String[]> DEVICE_BRAND_PATTERNS = List.of(
            new String[]{"sm-", "三星手机"},
            new String[]{"m210", "小米手机"},
            new String[]{"huawei", "华为手机"},
            new String[]{"honor", "荣耀手机"},
            new String[]{"oppo", "OPPO手机"},
            new String[]{"vivo", "VIVO手机"},
            new String[]{"oneplus", "一加手机"},
            new String[]{"pixel", "Google Pixel手机"},
            new String[]{"redmi", "Redmi Series"},
            new String[]{"samsung", "Samsung Series"}
    );

    private UserAgentParser() {
    }

    public record DeviceInfo(String deviceType, String deviceModel, String os) {
    }

    public static DeviceInfo parse(String userAgent) {
        if (StrUtil.isBlank(userAgent)) {
            return new DeviceInfo("Unknown", "Unknown Model", "Unknown OS");
        }
        String uaLower = userAgent.toLowerCase(Locale.ROOT);

        String deviceType = resolveDeviceType(uaLower);
        String deviceModel = resolveDeviceModel(uaLower, deviceType);
        String os = resolveOs(uaLower);

        return new DeviceInfo(
                StrUtil.subPre(deviceType, 50),
                StrUtil.subPre(deviceModel, 100),
                StrUtil.subPre(os, 50)
        );
    }

    private static String resolveDeviceType(String uaLower) {
        if (uaLower.contains("iphone")) {
            return "iPhone";
        }
        if (uaLower.contains("ipad")) {
            return "iPad";
        }
        if (uaLower.contains("android")) {
            return "Android";
        }
        if (uaLower.contains("windows phone")) {
            return "Windows Phone";
        }
        if (uaLower.contains("windows")) {
            return "Windows";
        }
        if (uaLower.contains("macintosh") || uaLower.contains("mac os") || uaLower.contains("macos")) {
            return "macOS";
        }
        if (uaLower.contains("linux")) {
            return "Linux";
        }
        if (uaLower.contains("mobile")) {
            return "Mobile";
        }
        if (uaLower.contains("tablet")) {
            return "Tablet";
        }
        return "Unknown";
    }

    private static String resolveDeviceModel(String uaLower, String deviceType) {
        for (String[] entry : DEVICE_BRAND_PATTERNS) {
            if (uaLower.contains(entry[0])) {
                return entry[1];
            }
        }
        return switch (deviceType) {
            case "iPhone" -> "iPhone";
            case "iPad" -> "iPad";
            case "Android" -> "Android设备";
            case "Windows Phone" -> "Windows Phone";
            default -> "Unknown Model";
        };
    }

    private static String resolveOs(String uaLower) {
        if (uaLower.contains("ios") || uaLower.contains("iphone os")) {
            Matcher m = IOS_VERSION_PATTERN.matcher(uaLower);
            if (m.find()) {
                return "iOS " + m.group(1).replace('_', '.');
            }
            return "iOS";
        }
        if (uaLower.contains("android")) {
            Matcher m = ANDROID_VERSION_PATTERN.matcher(uaLower);
            if (m.find()) {
                return "Android " + m.group(1);
            }
            return "Android";
        }
        if (uaLower.contains("windows")) {
            return "Windows";
        }
        if (uaLower.contains("mac os") || uaLower.contains("macos") || uaLower.contains("macintosh")) {
            return "macOS";
        }
        if (uaLower.contains("linux")) {
            return "Linux";
        }
        return "Unknown OS";
    }
}
