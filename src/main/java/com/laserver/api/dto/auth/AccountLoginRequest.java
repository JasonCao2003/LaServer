package com.laserver.api.dto.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * /account/auth/login 与 /account/login 通用请求体。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AccountLoginRequest {

    private String user;
    private String device;
    private String key;
    private String type;
    private String deviceName;
    private Boolean requestRecoveryToken;
}
