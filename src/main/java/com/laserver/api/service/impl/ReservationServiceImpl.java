package com.laserver.api.service.impl;

import com.laserver.api.service.ReservationService;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 预约座位服务实现（对应 LaServer_PY service/reservation/reserve.py）。
 */
@Service
public class ReservationServiceImpl implements ReservationService {

    private static final String ZERO_HMAC = "0000000000000000000000000000000000000000000000000000000000000000";

    @Override
    public Map<String, Object> reserve() {
        long now = System.currentTimeMillis() / 1000L;
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("status", true);
        resp.put("msg", "OK");
        resp.put("timestamp", now);
        resp.put("hmac", ZERO_HMAC);
        resp.put("bench_id", 5);
        resp.put("seat_id", 1);
        resp.put("room_ip", "127.0.0.1");
        resp.put("room_port", 8443);
        resp.put("platform_filter", 0);
        resp.put("event_id", 8);
        resp.put("base_event_id", 8);
        resp.put("subevent_id", 0);
        return resp;
    }
}
