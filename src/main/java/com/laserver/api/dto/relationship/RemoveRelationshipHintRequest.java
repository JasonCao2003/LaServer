package com.laserver.api.dto.relationship;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RemoveRelationshipHintRequest extends UserSessionRequest {

    private String friend;
    private Object hint;
}
