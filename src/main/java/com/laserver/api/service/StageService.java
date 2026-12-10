package com.laserver.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.laserver.api.dto.stage.StageGetRequest;
import com.laserver.api.dto.stage.StageSetRequest;
import com.laserver.api.pojo.Stage;

import java.util.Map;

public interface StageService extends IService<Stage> {

    /**
     * {@code POST /service/stage/api/v1/get}
     */
    Map<String, Object> getStage(StageGetRequest req);

    /**
     * {@code POST /service/stage/api/v1/set}
     */
    Map<String, Object> setStage(StageSetRequest req);

    /**
     * {@code POST /service/stage/api/v1/friends_in_apartments}
     */
    Map<String, Object> friendsInApartments();

    /**
     * {@code POST /service/stage/api/v1/leave_apartment}
     */
    Map<String, Object> leaveApartment();

    /**
     * {@code POST /service/stage/api/v1/update_apartment_status}
     */
    Map<String, Object> updateApartmentStatus();
}
