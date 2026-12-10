package com.laserver.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.pojo.Infraction;

import java.util.Map;

public interface InfractionService extends IService<Infraction> {

    /**
     * {@code POST /service/infraction/api/v1/get_infractions_status_decorated}
     */
    Map<String, Object> getInfractionsStatusDecorated(UserSessionRequest req);
}
