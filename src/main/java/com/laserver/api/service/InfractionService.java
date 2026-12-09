package com.laserver.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.databind.JsonNode;
import com.laserver.api.pojo.Infraction;
import org.springframework.http.ResponseEntity;

public interface InfractionService extends IService<Infraction> {

    /**
     * {@code POST /service/infraction/api/v1/get_infractions_status_decorated}
     */
    ResponseEntity<JsonNode> getInfractionsStatusDecorated(ApiRequest request);
}
