package com.laserver.api.dto.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * /account/device_capabilities/lookup 请求体。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeviceCapabilitiesLookupRequest {

    private String user;
    private String deviceDesc;
}
