package com.laserver.api.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 资源认证 Token 响应（对应 POST /service/auth/api/v1/token）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResourceAuthTokenResponse {

    private String host;
    private String prefix;
    private String status;
    private String token;
}
