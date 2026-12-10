package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.dto.stage.StageGetRequest;
import com.laserver.api.dto.stage.StageSetRequest;
import com.laserver.api.mapper.StageMapper;
import com.laserver.api.pojo.Stage;
import com.laserver.api.service.StageService;
import com.laserver.api.util.StageStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 共享空间与公寓（Stage）服务实现（对应 LaServer_PY service/stage/*）。
 */
@Service
@RequiredArgsConstructor
public class StageServiceImpl extends ServiceImpl<StageMapper, Stage> implements StageService {

    private static final String NIL_ID = "00000000-0000-0000-0000-000000000000";

    private final StageStore stageStore;

    @Override
    public Map<String, Object> getStage(StageGetRequest req) {
        String stageId = req != null ? StrUtil.trim(req.getStageId()) : "";
        String levelId = req != null ? StrUtil.trim(req.getLevelId()) : "";
        if (StrUtil.isBlank(stageId) && StrUtil.isNotBlank(levelId)) {
            stageId = levelId + "_CNDL";
        }

        String caller = req != null ? StrUtil.nullToEmpty(req.getUser()) : "";
        String target = req != null ? StrUtil.nullToEmpty(req.getUserId()) : "";
        if (NIL_ID.equals(target)) {
            target = "";
        }
        String owner = StrUtil.isNotBlank(target) ? target : caller;

        JSONObject rec = stageStore.load(stageId, owner);
        JSONArray props = rec.getJSONArray("props");
        long seq = rec.getLong("sequence", 1L);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("level_id", StrUtil.blankToDefault(levelId, rec.getStr("level_id", "")));
        resp.put("props", props != null ? props : List.of());
        resp.put("sequence", seq);
        resp.put("stage_id", stageId);
        resp.put("status", "OK");
        resp.put("user_id", StrUtil.blankToDefault(rec.getStr("user_id"), StrUtil.blankToDefault(owner, NIL_ID)));
        resp.put("updated_at", rec.getLong("updated_at", 0L));
        return resp;
    }

    @Override
    public Map<String, Object> setStage(StageSetRequest req) {
        if (req == null) {
            return Map.of("status", "OK");
        }
        String stageId = StrUtil.trim(req.getStageId());
        String levelId = StrUtil.trim(req.getLevelId());
        if (StrUtil.isBlank(stageId) && StrUtil.isNotBlank(levelId)) {
            stageId = levelId + "_CNDL";
        }

        String userId = StrUtil.nullToEmpty(req.getUser());
        if (StrUtil.isBlank(userId)) {
            String candidate = StrUtil.nullToEmpty(req.getUserId());
            if (!candidate.startsWith(NIL_ID)) {
                userId = candidate;
            }
        }

        List<Map<String, Object>> propsList = req.resolvePropsList();
        if (propsList != null && StrUtil.isNotBlank(stageId)) {
            stageStore.setProps(stageId, propsList, levelId, userId, req.getSequence());
        }
        return Map.of("status", "OK");
    }

    @Override
    public Map<String, Object> friendsInApartments() {
        return Map.of("friends", List.of());
    }

    @Override
    public Map<String, Object> leaveApartment() {
        return Map.of("result", "success");
    }

    @Override
    public Map<String, Object> updateApartmentStatus() {
        return Map.of("result", "success");
    }
}
