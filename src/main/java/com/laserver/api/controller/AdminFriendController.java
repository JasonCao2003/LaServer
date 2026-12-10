package com.laserver.api.controller;

import com.laserver.api.dto.admin.AdminFriendClearRequest;
import com.laserver.api.dto.admin.AdminFriendListRequest;
import com.laserver.api.dto.admin.AdminFriendSetRequest;
import com.laserver.api.service.AdminFriendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "后台好友管理", description = "主控面板好友列表查询、双向增删与清空接口")
@RestController
@RequiredArgsConstructor
public class AdminFriendController {

    private final AdminFriendService adminFriendService;

    @Operation(summary = "查询账号好友列表")
    @RequestMapping(path = "/admin/api/friends_list", method = {RequestMethod.POST, RequestMethod.GET})
    public ResponseEntity<Map<String, Object>> listFriends(
            @RequestBody(required = false) AdminFriendListRequest body,
            @RequestParam(value = "user", required = false) String user,
            @RequestParam(value = "keyword", required = false) String keyword) {
        AdminFriendListRequest req = body != null ? body : new AdminFriendListRequest();
        if (req.getUser() == null) {
            req.setUser(user);
        }
        if (req.getKeyword() == null) {
            req.setKeyword(keyword);
        }
        return ResponseEntity.ok(adminFriendService.listFriends(req));
    }

    @Operation(summary = "双向添加/删除/恢复好友")
    @RequestMapping(path = "/admin/api/friends_set", method = {RequestMethod.POST, RequestMethod.GET})
    public ResponseEntity<Map<String, Object>> setFriends(
            @RequestBody(required = false) AdminFriendSetRequest body,
            @RequestParam(value = "user", required = false) String user,
            @RequestParam(value = "friend", required = false) String friend,
            @RequestParam(value = "action", required = false) String action) {
        AdminFriendSetRequest req = body != null ? body : new AdminFriendSetRequest();
        if (req.getUser() == null) {
            req.setUser(user);
        }
        if (req.getFriend() == null) {
            req.setFriend(friend);
        }
        if (req.getAction() == null) {
            req.setAction(action);
        }
        return ResponseEntity.ok(adminFriendService.setFriends(req));
    }

    @Operation(summary = "清空账号全部好友")
    @RequestMapping(path = "/admin/api/friends_clear", method = {RequestMethod.POST, RequestMethod.GET})
    public ResponseEntity<Map<String, Object>> clearFriends(
            @RequestBody(required = false) AdminFriendClearRequest body,
            @RequestParam(value = "user", required = false) String user) {
        AdminFriendClearRequest req = body != null ? body : new AdminFriendClearRequest();
        if (req.getUser() == null) {
            req.setUser(user);
        }
        return ResponseEntity.ok(adminFriendService.clearFriends(req));
    }
}
