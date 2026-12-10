package com.laserver.api.dto.stage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class StageSetRequest extends UserSessionRequest {

    private String stageId;
    private String levelId;
    private Long sequence;
    private Object props;
    private List<Map<String, Object>> prop;
    private List<Map<String, Object>> items;
    private List<Map<String, Object>> placements;
    private List<Map<String, Object>> stageProps;
    private List<Map<String, Object>> propsList;
    private List<Map<String, Object>> objects;
    private List<Map<String, Object>> propsData;

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> resolvePropsList() {
        if (props instanceof List<?> list) {
            return (List<Map<String, Object>>) list;
        }
        if (props instanceof Map<?, ?> m && m.get("items") instanceof List<?> nested) {
            return (List<Map<String, Object>>) nested;
        }
        for (List<Map<String, Object>> candidate : Arrays.asList(
                prop, items, placements, stageProps, propsList, objects, propsData)) {
            if (candidate != null && !candidate.isEmpty()) {
                return candidate;
            }
        }
        return null;
    }
}
