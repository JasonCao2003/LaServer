package com.laserver.api.controller;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.relationship.BoatFollowRequest;
import com.laserver.api.dto.relationship.ClaimFreeGiftRequest;
import com.laserver.api.dto.relationship.SendFreeGiftRequest;
import com.laserver.api.dto.relationship.UpdateConstellationPagesRequest;
import com.laserver.api.service.RelationshipService;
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

@Tag(name = "关系服务", description = "星盘分页、赠礼（心火/爱心）与关注作者接口")
@RestController
@RequiredArgsConstructor
public class RelationshipController {

    private final RelationshipService relationshipService;

    @Operation(summary = "获取全部好友摘要")
    @PostMapping("/service/relationship/api/v1/get_all_friend_gist")
    public ResponseEntity<Map<String, Object>> getAllFriendGist() {
        return ResponseEntity.ok(relationshipService.getAllFriendGist());
    }

    @Operation(summary = "获取粉丝关注数")
    @PostMapping("/service/relationship/api/v1/get_follower_count")
    public ResponseEntity<Map<String, Object>> getFollowerCount(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(relationshipService.getFollowerCount(req));
    }

    @Operation(summary = "更新星盘好友分页布局")
    @RequestMapping(path = "/service/relationship/api/v1/update_friend_constellation_pages",
            method = {RequestMethod.POST, RequestMethod.OPTIONS})
    public ResponseEntity<Map<String, Object>> updateFriendConstellationPages(
            @RequestBody(required = false) UpdateConstellationPagesRequest req,
            HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.ok(relationshipService.updateFriendConstellationPages(req));
    }

    @Operation(summary = "获取待处理赠礼列表")
    @PostMapping("/service/relationship/api/v1/free_gifts/get_pending")
    public ResponseEntity<Map<String, Object>> getPendingFreeGifts(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(relationshipService.getPendingFreeGifts(req));
    }

    @Operation(summary = "赠送心火或爱心")
    @RequestMapping(path = "/service/relationship/api/v1/free_gifts/send",
            method = {RequestMethod.POST, RequestMethod.OPTIONS})
    public ResponseEntity<Map<String, Object>> sendFreeGift(
            @RequestBody(required = false) SendFreeGiftRequest req,
            HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.ok(relationshipService.sendFreeGift(req));
    }

    @Operation(summary = "领取好友赠礼")
    @PostMapping("/service/relationship/api/v1/free_gifts/claim")
    public ResponseEntity<Map<String, Object>> claimFreeGift(
            @RequestBody(required = false) ClaimFreeGiftRequest req) {
        return ResponseEntity.ok(relationshipService.claimFreeGift(req));
    }

    @Operation(summary = "关注纸船作者")
    @PostMapping("/service/relationship/api/v1/add_follow")
    public ResponseEntity<Map<String, Object>> relationshipAddFollow(
            @RequestBody(required = false) BoatFollowRequest req) {
        return ResponseEntity.ok(relationshipService.relationshipAddFollow(req));
    }

    @Operation(summary = "修改关注者昵称")
    @PostMapping("/service/relationship/api/v1/set_follow_name")
    public ResponseEntity<Map<String, Object>> relationshipSetFollowName(
            @RequestBody(required = false) BoatFollowRequest req) {
        return ResponseEntity.ok(relationshipService.relationshipSetFollowName(req));
    }

    @Operation(summary = "取消关注纸船作者")
    @PostMapping("/service/relationship/api/v1/delete_follow")
    public ResponseEntity<Map<String, Object>> relationshipDeleteFollow(
            @RequestBody(required = false) BoatFollowRequest req) {
        return ResponseEntity.ok(relationshipService.relationshipDeleteFollow(req));
    }
}
