package com.laserver.api.service;

import com.laserver.api.dto.common.UserSessionRequest;

import java.util.Map;

public interface TrustService {

    /**
     * {@code POST /service/trust/api/v1/get_capped}
     */
    Map<String, Object> getCapped(UserSessionRequest req, String remoteIp, String userAgent);

    /**
     * {@code POST /service/trust/api/v1/get}
     */
    Map<String, Object> getTrust();
}
