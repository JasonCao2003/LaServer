package com.laserver.api.controller;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.relationship.CreateInviteRequest;
import com.laserver.api.dto.relationship.FriendPageQueryRequest;
import com.laserver.api.dto.relationship.InviteTokenRequest;
import com.laserver.api.dto.relationship.MaxCountRequest;
import com.laserver.api.dto.relationship.RemoveRelationshipHintRequest;
import com.laserver.api.dto.relationship.SetFriendBlockRequest;
import com.laserver.api.dto.relationship.SetFriendNameRequest;
import com.laserver.api.dto.relationship.VerifyInviteCodeRequest;
import com.laserver.api.service.AccountRelationshipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "好友与社交关系", description = "好友列表、星盘、屏蔽、邀请码与信任关系接口")
@RestController
@RequiredArgsConstructor
public class AccountRelationshipController {

    private final AccountRelationshipService accountRelationshipService;

    @Operation(summary = "获取黑名单好友列表")
    @PostMapping("/account/get_blocked_friends")
    public ResponseEntity<Map<String, Object>> getBlockedFriends(
            @RequestBody(required = false) FriendPageQueryRequest req) {
        return ResponseEntity.ok(accountRelationshipService.getBlockedFriends(req));
    }

    @Operation(summary = "设置好友备注名")
    @PostMapping("/account/set_friend_name")
    public ResponseEntity<Map<String, Object>> setFriendName(
            @RequestBody(required = false) SetFriendNameRequest req) {
        return ResponseEntity.ok(accountRelationshipService.setFriendName(req));
    }

    @Operation(summary = "屏蔽或解除屏蔽好友")
    @PostMapping("/account/set_friend_block")
    public ResponseEntity<Map<String, Object>> setFriendBlock(
            @RequestBody(required = false) SetFriendBlockRequest req) {
        return ResponseEntity.ok(accountRelationshipService.setFriendBlock(req));
    }

    @Operation(summary = "获取外部平台好友")
    @PostMapping("/account/get_external_friends")
    public ResponseEntity<Map<String, Object>> getExternalFriends(
            @RequestBody(required = false) MaxCountRequest req) {
        return ResponseEntity.ok(accountRelationshipService.getExternalFriends(req));
    }

    @Operation(summary = "获取缘分匹配列表")
    @PostMapping("/account/serendipity/get")
    public ResponseEntity<Map<String, Object>> getSerendipity(
            @RequestBody(required = false) MaxCountRequest req) {
        return ResponseEntity.ok(accountRelationshipService.getSerendipity(req));
    }

    @Operation(summary = "获取好友树关系能力定义")
    @PostMapping("/account/get_relationship_abilities")
    public ResponseEntity<Map<String, Object>> getRelationshipAbilities(
            @RequestBody(required = false) UserSessionRequest req,
            HttpServletRequest request) {
        return ResponseEntity.ok(accountRelationshipService.getRelationshipAbilities(req, request));
    }

    @Operation(summary = "获取好友邀请列表")
    @PostMapping("/account/get_invites")
    public ResponseEntity<Map<String, Object>> getInvites(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountRelationshipService.getInvites(req));
    }

    @Operation(summary = "获取在线好友列表")
    @PostMapping("/account/get_online_friends")
    public ResponseEntity<Map<String, Object>> getOnlineFriends(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountRelationshipService.getOnlineFriends(req));
    }

    @Operation(summary = "获取好友状态与星座分页")
    @RequestMapping(path = "/account/get_friend_statues", method = {RequestMethod.POST, RequestMethod.OPTIONS})
    public ResponseEntity<Map<String, Object>> getFriendStatues(
            @RequestBody(required = false) FriendPageQueryRequest req,
            HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.ok(accountRelationshipService.getFriendStatues(req));
    }

    @Operation(summary = "获取好友列表")
    @PostMapping("/account/get_friends")
    public ResponseEntity<Map<String, Object>> getFriends(
            @RequestBody(required = false) FriendPageQueryRequest req) {
        return ResponseEntity.ok(accountRelationshipService.getFriends(req));
    }

    @Operation(summary = "获取信任等级定义")
    @PostMapping("/account/trust/get_trust_tier_defs")
    public ResponseEntity<Map<String, Object>> getTrustTierDefs() {
        return ResponseEntity.ok(accountRelationshipService.getTrustTierDefs());
    }

    @Operation(summary = "获取信任群组定义")
    @PostMapping("/account/trust/get_trust_group_defs")
    public ResponseEntity<Map<String, Object>> getTrustGroupDefs(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountRelationshipService.getTrustGroupDefs(req));
    }

    @Operation(summary = "获取信任活动定义")
    @PostMapping("/account/trust/get_trust_activity_defs")
    public ResponseEntity<Map<String, Object>> getTrustActivityDefs(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountRelationshipService.getTrustActivityDefs(req));
    }

    @Operation(summary = "创建好友邀请码")
    @PostMapping("/account/create_invite")
    public ResponseEntity<Map<String, Object>> createInvite(
            @RequestBody(required = false) CreateInviteRequest req) {
        return ResponseEntity.ok(accountRelationshipService.createInvite(req));
    }

    @Operation(summary = "校验好友邀请码")
    @PostMapping("/account/code/verify")
    public ResponseEntity<Map<String, Object>> verifyInviteCode(
            @RequestBody(required = false) VerifyInviteCodeRequest req) {
        return ResponseEntity.ok(accountRelationshipService.verifyInviteCode(req));
    }

    @Operation(summary = "检查邀请令牌是否存在")
    @PostMapping("/account/check_invite")
    public ResponseEntity<Map<String, Object>> checkInvite(
            @RequestBody(required = false) InviteTokenRequest req) {
        return ResponseEntity.ok(accountRelationshipService.checkInvite(req));
    }

    @Operation(summary = "接受好友邀请")
    @PostMapping("/account/accept_invite")
    public ResponseEntity<Map<String, Object>> acceptInvite(
            @RequestBody(required = false) InviteTokenRequest req) {
        return ResponseEntity.ok(accountRelationshipService.acceptInvite(req));
    }

    @Operation(summary = "删除好友邀请")
    @PostMapping("/account/delete_invite")
    public ResponseEntity<Map<String, Object>> deleteInvite(
            @RequestBody(required = false) InviteTokenRequest req) {
        return ResponseEntity.ok(accountRelationshipService.deleteInvite(req));
    }

    @Operation(summary = "消除关系提示 (Hint)")
    @PostMapping("/account/remove_relationship_hint")
    public ResponseEntity<Map<String, Object>> removeRelationshipHint(
            @RequestBody(required = false) RemoveRelationshipHintRequest req) {
        return ResponseEntity.ok(accountRelationshipService.removeRelationshipHint(req));
    }
}
