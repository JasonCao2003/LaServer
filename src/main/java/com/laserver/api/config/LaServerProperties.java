package com.laserver.api.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * LaServer 运行配置属性（对应 LaServer_PY 中的环境变量与面板配置）。
 */
@Data
@Component
@ConfigurationProperties(prefix = "laserver")
public class LaServerProperties {

    /**
     * 可选：外部配置文件目录（对应 LaServer_PY 的 config/ 目录，存放 motd_config.json、event_schedule.json、map.json 等）。
     */
    private String configDir = "";
    private boolean autoCreateAccount = true;
    private AutoAuth autoAuth = new AutoAuth();
    private ResourceAuth resourceAuth = new ResourceAuth();
    private DefaultCurrency defaultCurrency = new DefaultCurrency();

    @Data
    public static class AutoAuth {
        private boolean enabled = false;
        private long since = 0L;
        /**
         * 可选：指向 Python 面板写入的 config/auto_auth.json，若存在则优先读取。
         */
        private String configPath;
    }

    @Data
    public static class ResourceAuth {
        private String host = "sky.resources.cdn.thatgamecompany.com";
        private String prefix = "";
        private String status = "OK";
        private String token = "";
    }

    @Data
    public static class DefaultCurrency {
        private long candles = 0L;
        private long heart = 0L;
        private long heartWax = 0L;
        private long prestige = 0L;
        private long prestigeVip = 0L;
        private long prestigeWax = 0L;
        private long seasonCandle = 0L;
        private long seasonWax = 0L;
        private long seasonWax14 = 0L;
        private long seasonHeart = 0L;
        private long seasonPassToken = 0L;
        private long vip = 0L;
        private long wax = 3L;
    }
}
