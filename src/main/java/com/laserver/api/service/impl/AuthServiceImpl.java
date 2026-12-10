package com.laserver.api.service.impl;

import com.laserver.api.config.LaServerProperties;
import com.laserver.api.dto.auth.ResourceAuthTokenResponse;
import com.laserver.api.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final LaServerProperties properties;

    @Override
    public ResourceAuthTokenResponse getAuthToken() {
        LaServerProperties.ResourceAuth cfg = properties.getResourceAuth();
        return new ResourceAuthTokenResponse(
                cfg.getHost(),
                cfg.getPrefix(),
                cfg.getStatus(),
                cfg.getToken()
        );
    }
}
