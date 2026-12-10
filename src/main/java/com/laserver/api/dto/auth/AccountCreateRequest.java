package com.laserver.api.dto.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.Map;

/**
 * /account/create 请求体（兼容 0.5.0 以下老客户端）。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AccountCreateRequest {

    private String deviceName;
    private String language;
    private Object tosVersion;
    private Map<String, Object> linkExternal;
    private String deviceKey;
    private Object sigTs;
    private String sig;
    private Object hashes;
}
