package com.laserver.api.controller;

import com.laserver.api.dto.socialfeed.SocialFeedActionRequest;
import com.laserver.api.dto.socialfeed.SocialFeedCreateRequest;
import com.laserver.api.dto.socialfeed.SocialFeedGetByIdsRequest;
import com.laserver.api.dto.socialfeed.SocialFeedQueryRequest;
import com.laserver.api.service.SocialFeedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "社交动态服务", description = "纸船/留影蜡烛/共享空间留言服务接口")
@RestController
@RequiredArgsConstructor
public class SocialFeedController {

    private final SocialFeedService socialFeedService;

    @Operation(summary = "获取精选社交动态（v2）")
    @PostMapping("/service/social-feed/api/v2/get_curated_feeds")
    public ResponseEntity<Map<String, Object>> getCuratedFeed(
            @RequestBody(required = false) SocialFeedQueryRequest req) {
        return ResponseEntity.ok(socialFeedService.getCuratedFeed(req));
    }

    @Operation(summary = "获取用户/池子社交动态（v1）")
    @PostMapping("/service/social-feed/api/v1/get_user_feeds")
    public ResponseEntity<Map<String, Object>> getUserFeedsV1(
            @RequestBody(required = false) SocialFeedQueryRequest req) {
        return ResponseEntity.ok(socialFeedService.getUserFeedsV1(req));
    }

    @Operation(summary = "按 ID 批量获取社交动态详情")
    @PostMapping("/service/social-feed/api/v1/get_by_ids")
    public ResponseEntity<Map<String, Object>> getByIdsV1(
            @RequestBody(required = false) SocialFeedGetByIdsRequest req) {
        return ResponseEntity.ok(socialFeedService.getByIdsV1(req));
    }

    @Operation(summary = "创建社交动态")
    @PostMapping("/service/social-feed/api/v1/create")
    public ResponseEntity<Map<String, Object>> socialFeedCreate(
            @RequestBody(required = false) SocialFeedCreateRequest req) {
        return ResponseEntity.ok(socialFeedService.socialFeedCreate(req));
    }

    @Operation(summary = "隐藏社交动态")
    @PostMapping("/service/social-feed/api/v1/hide")
    public ResponseEntity<Map<String, Object>> socialFeedHide(
            @RequestBody(required = false) SocialFeedActionRequest req) {
        return ResponseEntity.ok(socialFeedService.socialFeedHide(req));
    }

    @Operation(summary = "点赞或取消点赞")
    @PostMapping("/service/social-feed/api/v1/like")
    public ResponseEntity<Map<String, Object>> like(
            @RequestBody(required = false) SocialFeedActionRequest req) {
        return ResponseEntity.ok(socialFeedService.like(req));
    }

    @Operation(summary = "超级点赞（送心，消耗蜡烛）")
    @PostMapping("/service/social-feed/api/v1/super_like")
    public ResponseEntity<Map<String, Object>> socialFeedSuperLike(
            @RequestBody(required = false) SocialFeedActionRequest req) {
        return ResponseEntity.ok(socialFeedService.socialFeedSuperLike(req));
    }

    @Operation(summary = "删除社交动态")
    @PostMapping("/service/social-feed/api/v1/delete")
    public ResponseEntity<Map<String, Object>> socialFeedDelete(
            @RequestBody(required = false) SocialFeedActionRequest req) {
        return ResponseEntity.ok(socialFeedService.socialFeedDelete(req));
    }

    @Operation(summary = "编辑或替换社交动态")
    @PostMapping("/service/social-feed/api/v1/edit")
    public ResponseEntity<Map<String, Object>> socialFeedEdit(
            @RequestBody(required = false) SocialFeedActionRequest req) {
        return ResponseEntity.ok(socialFeedService.socialFeedEdit(req));
    }

    @Operation(summary = "获取社交动态互动统计")
    @PostMapping("/service/social-feed/api/v1/get_reactions")
    public ResponseEntity<Map<String, Object>> socialFeedGetReactions(
            @RequestBody(required = false) SocialFeedActionRequest req) {
        return ResponseEntity.ok(socialFeedService.socialFeedGetReactions(req));
    }

    @Operation(summary = "获取评论列表")
    @PostMapping("/service/social-feed/api/v2/comments")
    public ResponseEntity<Map<String, Object>> socialFeedComments(
            @RequestBody(required = false) SocialFeedActionRequest req) {
        return ResponseEntity.ok(socialFeedService.socialFeedComments(req));
    }

    @Operation(summary = "举报社交动态")
    @PostMapping("/service/social-feed/api/v1/report")
    public ResponseEntity<Map<String, Object>> socialFeedReport(
            @RequestBody(required = false) SocialFeedActionRequest req) {
        return ResponseEntity.ok(socialFeedService.socialFeedReport(req));
    }

    @Operation(summary = "获取笔友列表")
    @PostMapping("/service/social-feed/api/v2/get_penpals")
    public ResponseEntity<Map<String, Object>> socialFeedGetPenpals() {
        return ResponseEntity.ok(socialFeedService.socialFeedGetPenpals());
    }

    @Operation(summary = "按 ID 获取笔友来信")
    @PostMapping("/service/social-feed/api/v2/get_penpal_by_id")
    public ResponseEntity<Map<String, Object>> socialFeedGetPenpalById(
            @RequestBody(required = false) SocialFeedActionRequest req) {
        return ResponseEntity.ok(socialFeedService.socialFeedGetPenpalById(req));
    }
}
