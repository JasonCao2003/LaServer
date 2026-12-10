package com.laserver.api.dto.economy;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * /account/buy_candle_wax 请求体（兼容多种锻造来源字段）。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BuyCandleWaxRequest {

    private String user;
    private String userId;
    private String session;
    private Object cost;
    private Object count;
    private String forgeCurrency;
    private String sourceType;
    private String currency;

    private final Map<String, Object> extraFields = new LinkedHashMap<>();

    @JsonAnySetter
    public void addExtraField(String key, Object value) {
        extraFields.put(key, value);
    }

    public String resolveUserId() {
        return StrUtil.isNotBlank(user) ? user : userId;
    }

    public Map<String, Object> toFullMap() {
        Map<String, Object> map = new LinkedHashMap<>(extraFields);
        if (forgeCurrency != null) map.put("forge_currency", forgeCurrency);
        if (sourceType != null) map.put("source_type", sourceType);
        if (currency != null) map.put("currency", currency);
        return map;
    }
}
