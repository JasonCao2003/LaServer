package com.laserver.api.dto.status;

import lombok.Data;

/**
 * 状态解锁条目响应对象。
 */
@Data
public class StatusUnlockVo {

    private String name;
    private String type;
    private Boolean ack;
    private Long unlockedAt;
}
