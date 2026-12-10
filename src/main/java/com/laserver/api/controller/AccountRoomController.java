package com.laserver.api.controller;

import com.laserver.api.dto.room.FindPreviousOrEmptyRequest;
import com.laserver.api.dto.room.JoinFriendGameRequest;
import com.laserver.api.dto.room.SetJoinableRequest;
import com.laserver.api.service.AccountRoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "账号房间与联机", description = "加入好友游戏、房间分配与可加入状态接口")
@RestController
@RequiredArgsConstructor
public class AccountRoomController {

    private final AccountRoomService accountRoomService;

    @Operation(summary = "加入好友游戏")
    @PostMapping("/account/join_friend_game")
    public ResponseEntity<Map<String, Object>> joinFriendGame(
            @RequestBody(required = false) JoinFriendGameRequest req) {
        return ResponseEntity.ok(accountRoomService.joinFriendGame(req));
    }

    @Operation(summary = "查找上次或空闲房间")
    @PostMapping("/account/find_previous_or_empty")
    public ResponseEntity<Map<String, Object>> findPreviousOrEmpty(
            @RequestBody(required = false) FindPreviousOrEmptyRequest req) {
        return ResponseEntity.ok(accountRoomService.findPreviousOrEmpty(req));
    }

    @Operation(summary = "设置房间可加入状态")
    @PostMapping("/account/set_joinable")
    public ResponseEntity<Map<String, Object>> setJoinable(
            @RequestBody(required = false) SetJoinableRequest req) {
        return ResponseEntity.ok(accountRoomService.setJoinable(req));
    }
}
