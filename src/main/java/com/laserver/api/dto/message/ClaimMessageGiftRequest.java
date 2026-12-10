package com.laserver.api.dto.message;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaimMessageGiftRequest extends UserSessionRequest {

    private String fromId;
    private Object giftId;
    private List<Object> giftIds;
    private List<Object> messages;
    private List<Object> gifts;
}
