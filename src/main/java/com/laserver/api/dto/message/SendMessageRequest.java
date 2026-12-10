package com.laserver.api.dto.message;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laserver.api.dto.common.UserSessionRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SendMessageRequest extends UserSessionRequest {

    private String msg;
    private String chatMsg;
    private String message;
    private String ch;
    private String channel;
    private String target;
    private String recvUser;
    private String friendId;
    private Object giftType;
    private Object type;

    public String resolveChatMessage() {
        if (StrUtil.isNotEmpty(msg)) {
            return msg;
        }
        if (StrUtil.isNotEmpty(chatMsg)) {
            return chatMsg;
        }
        return message;
    }

    public String resolveChannel() {
        if (StrUtil.isNotBlank(ch)) {
            return ch;
        }
        if (StrUtil.isNotBlank(channel)) {
            return channel;
        }
        return "global";
    }

    public String resolveTarget() {
        if (StrUtil.isNotBlank(target)) {
            return target;
        }
        if (StrUtil.isNotBlank(recvUser)) {
            return recvUser;
        }
        return friendId;
    }
}
