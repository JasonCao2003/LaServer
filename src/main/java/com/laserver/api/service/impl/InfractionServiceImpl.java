package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.mapper.InfractionMapper;
import com.laserver.api.pojo.Infraction;
import com.laserver.api.pojo.User;
import com.laserver.api.service.InfractionService;
import com.laserver.api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 违规状态查询服务实现（对应 LaServer_PY service/infraction/get_infractions_status_decorated.py）。
 */
@Service
@RequiredArgsConstructor
public class InfractionServiceImpl extends ServiceImpl<InfractionMapper, Infraction> implements InfractionService {

    private static final Map<String, Integer> SEVERITY_RANK = Map.of(
            "low", 1,
            "medium", 2,
            "high", 3
    );

    private final UserService userService;

    @Override
    public Map<String, Object> getInfractionsStatusDecorated(UserSessionRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session or user not found");
        }

        LocalDateTime nowUtc = LocalDateTime.now(ZoneOffset.UTC);
        List<Infraction> active = lambdaQuery()
                .eq(Infraction::getUserId, user.getId())
                .eq(Infraction::getStatus, "active")
                .and(w -> w.isNull(Infraction::getEndTime).or().gt(Infraction::getEndTime, nowUtc))
                .list();

        Map<String, Object> accessStatus = null;
        if (!active.isEmpty()) {
            String topSeverity = "low";
            int topRank = 0;
            for (Infraction inf : active) {
                String sev = StrUtil.blankToDefault(inf.getSeverity(), "low");
                int rank = SEVERITY_RANK.getOrDefault(sev, 1);
                if (rank > topRank) {
                    topRank = rank;
                    topSeverity = sev;
                }
            }
            accessStatus = new LinkedHashMap<>();
            accessStatus.put("restricted", true);
            accessStatus.put("reason", "Account has active infractions");
            accessStatus.put("infractions_count", active.size());
            accessStatus.put("severity", topSeverity);
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("status", "OK");
        resp.put("access_status", accessStatus);
        return resp;
    }
}
