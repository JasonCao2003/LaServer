package com.laserver.api.dto.shop;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchaseDyeRequest extends UserSessionRequest {

    private String unlockName;
    private List<String> primarySlot;
    private List<String> secondarySlot;
}
