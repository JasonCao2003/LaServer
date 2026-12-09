package com.laserver.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.databind.JsonNode;
import com.laserver.api.pojo.Stage;
import org.springframework.http.ResponseEntity;

public interface StageService extends IService<Stage> {

    /**
     * {@code POST /service/stage/api/v1/get}
     */
    ResponseEntity<JsonNode> getStage(ApiRequest request);

    /**
     * {@code POST /service/stage/api/v1/set}
     */
    ResponseEntity<JsonNode> setStage(ApiRequest request);

    /**
     * {@code POST /service/stage/api/v1/friends_in_apartments}
     */
    ResponseEntity<JsonNode> friendsInApartments(ApiRequest request);

    /**
     * {@code POST /service/stage/api/v1/leave_apartment}
     */
    ResponseEntity<JsonNode> leaveApartment(ApiRequest request);

    /**
     * {@code POST /service/stage/api/v1/update_apartment_status}
     */
    ResponseEntity<JsonNode> updateApartmentStatus(ApiRequest request);
}
