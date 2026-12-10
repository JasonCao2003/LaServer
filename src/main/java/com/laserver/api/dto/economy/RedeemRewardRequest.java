package com.laserver.api.dto.economy;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * /account/redeem_reward 请求体。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RedeemRewardRequest {

    private String user;
    private String session;
    private String id;
}
