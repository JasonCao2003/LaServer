package com.laserver.api.service;

import com.laserver.api.dto.admin.AdminFriendClearRequest;
import com.laserver.api.dto.admin.AdminFriendListRequest;
import com.laserver.api.dto.admin.AdminFriendSetRequest;

import java.util.Map;

public interface AdminFriendService {

    /**
     * {@code POST/GET /admin/api/friends_list}
     */
    Map<String, Object> listFriends(AdminFriendListRequest req);

    /**
     * {@code POST/GET /admin/api/friends_set}
     */
    Map<String, Object> setFriends(AdminFriendSetRequest req);

    /**
     * {@code POST/GET /admin/api/friends_clear}
     */
    Map<String, Object> clearFriends(AdminFriendClearRequest req);
}
