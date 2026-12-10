package com.laserver.api.dto.geonote;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeonoteQueryRequest extends UserSessionRequest {

    private Object levelId;
    private Object level;
    private Integer limit;
    private Integer n;

    public Object resolveLevelId() {
        return levelId != null ? levelId : level;
    }

    public int resolveLimit(int defaultLimit) {
        Integer v = limit != null ? limit : n;
        if (v == null || v <= 0) {
            return defaultLimit;
        }
        return Math.min(v, 200);
    }
}
