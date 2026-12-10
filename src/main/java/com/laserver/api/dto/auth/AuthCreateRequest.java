package com.laserver.api.dto.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * /account/auth/create 请求体。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthCreateRequest {

    private String type;
    private String deviceName;
    private String deviceToken;
    private Object production;
    private Object tosVersion;
    private String deviceKey;
    private Object sigTs;
    private String sig;
    private Object hashes;
}
