package com.laserver.api.dto.admin;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AdminFriendSetRequest {

    private String user;
    private String friend;
    private String friendId;
    private String action;
    private String state;

    public String resolveFriendId() {
        return StrUtil.isNotBlank(friend) ? friend.trim() : StrUtil.nullToEmpty(friendId).trim();
    }

    public String resolveAction() {
        String raw = StrUtil.isNotBlank(action) ? action : StrUtil.blankToDefault(state, "add");
        String normalized = raw.trim().toLowerCase();
        if ("del".equals(normalized) || "delete".equals(normalized)) {
            return "remove";
        }
        if ("create".equals(normalized) || "new".equals(normalized)) {
            return "add";
        }
        return normalized;
    }
}
