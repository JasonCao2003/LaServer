package com.laserver.api.service;

import java.util.Map;

public interface ReservationService {

    /**
     * {@code POST /service/reservation/api/v1/reserve}
     */
    Map<String, Object> reserve();
}
