package com.laserver.api.dto.status;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * /service/status/api/v1/add_unlock 请求体。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StatusUnlockAddRequest {

    private String user;
    private String session;
    private String name;
    private Boolean ack;
}
