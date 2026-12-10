package com.laserver.api.service;

import com.laserver.api.dto.room.FindPreviousOrEmptyRequest;
import com.laserver.api.dto.room.JoinFriendGameRequest;
import com.laserver.api.dto.room.SetJoinableRequest;

import java.util.Map;

public interface AccountRoomService {

    /**
     * {@code POST /account/join_friend_game}
     */
    Map<String, Object> joinFriendGame(JoinFriendGameRequest req);

    /**
     * {@code POST /account/find_previous_or_empty}
     */
    Map<String, Object> findPreviousOrEmpty(FindPreviousOrEmptyRequest req);

    /**
     * {@code POST /account/set_joinable}
     */
    Map<String, Object> setJoinable(SetJoinableRequest req);
}
