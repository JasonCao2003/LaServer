package com.laserver.api.service;

import com.laserver.api.dto.starwatch.StarwatchAuthRequest;

import java.util.Map;

public interface StarwatchAuthService {

    /**
     * {@code POST /starwatch/auth/api/v1/auth}
     */
    Map<String, Object> authenticate(StarwatchAuthRequest req);
}
