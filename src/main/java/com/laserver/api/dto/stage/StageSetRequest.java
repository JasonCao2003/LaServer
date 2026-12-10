package com.laserver.api.dto.stage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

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
        for (List<Map<String, Object>> candidate : List.of(
                prop != null ? prop : List.of(),
                items != null ? items : List.of(),
                placements != null ? placements : List.of(),
                stageProps != null ? stageProps : List.of(),
                propsList != null ? propsList : List.of(),
                objects != null ? objects : List.of(),
                propsData != null ? propsData : List.of())) {
            if (!candidate.isEmpty()) {
                return candidate;
            }
        }
        return null;
    }
}
