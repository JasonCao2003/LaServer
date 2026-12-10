package com.laserver.api.service;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.status.StatusUnlockAddRequest;
import com.laserver.api.dto.status.StatusUnlockDeleteRequest;

import java.util.Map;

public interface StatusService {

    /**
     * {@code POST /service/status/api/v1/add_unlock}
     */
    Map<String, Object> addUnlock(StatusUnlockAddRequest req);

    /**
     * {@code POST /service/status/api/v1/delete_unlock}
     */
    Map<String, Object> deleteUnlock(StatusUnlockDeleteRequest req);

    /**
     * {@code POST /service/status/api/v1/get_unlocks}
     */
    Map<String, Object> getUnlocksStatus(UserSessionRequest req);
}
