package com.laserver.api.service;

import com.laserver.api.dto.auth.ResourceAuthTokenResponse;

public interface AuthService {

    /**
     * {@code POST /service/auth/api/v1/token}
     */
    ResourceAuthTokenResponse getAuthToken();
}
