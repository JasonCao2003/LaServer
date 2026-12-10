package com.laserver.api.dto.starwatch;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StarwatchAuthRequest {

    private String sessionToken;
    private String deviceId;
}
