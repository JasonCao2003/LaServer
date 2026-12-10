package com.laserver.api.dto.profile;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * /account/userdata 与 /account/sync_user_data 通用请求体。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserDataSyncRequest {

    private String user;
    private String session;
    private Long time;
    private Long version;
    private String data;
}
