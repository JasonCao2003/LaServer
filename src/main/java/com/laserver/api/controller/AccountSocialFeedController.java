package com.laserver.api.controller;

import com.laserver.api.dto.socialfeed.SocialFeedActionRequest;
import com.laserver.api.dto.socialfeed.SocialFeedCreateRequest;
import com.laserver.api.dto.socialfeed.SocialFeedQueryRequest;
import com.laserver.api.service.AccountSocialFeedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "账号社交动态", description = "纸船/留影/留言的账号层创建、查询、点赞与删除接口")
@RestController
@RequiredArgsConstructor
public class AccountSocialFeedController {

    private final AccountSocialFeedService accountSocialFeedService;

    @Operation(summary = "创建社交动态")
    @PostMapping("/account/social_feed/create")
    public ResponseEntity<Map<String, Object>> createSocialFeed(
            @RequestBody(required = false) SocialFeedCreateRequest req) {
        return ResponseEntity.ok(accountSocialFeedService.createSocialFeed(req));
    }

    @Operation(summary = "获取用户/池子社交动态")
    @PostMapping("/account/social_feed/get_user_feeds")
    public ResponseEntity<Map<String, Object>> getUserFeeds(
            @RequestBody(required = false) SocialFeedQueryRequest req) {
        return ResponseEntity.ok(accountSocialFeedService.getUserFeeds(req));
    }

    @Operation(summary = "获取精选社交动态")
    @PostMapping("/account/social_feed/get_curated_feeds")
    public ResponseEntity<Map<String, Object>> getCuratedFeeds(
            @RequestBody(required = false) SocialFeedQueryRequest req) {
        return ResponseEntity.ok(accountSocialFeedService.getCuratedFeeds(req));
    }

    @Operation(summary = "获取社交动态互动统计")
    @PostMapping("/account/social_feed/get_reactions")
    public ResponseEntity<Map<String, Object>> getSocialFeedReactions(
            @RequestBody(required = false) SocialFeedActionRequest req) {
        return ResponseEntity.ok(accountSocialFeedService.getSocialFeedReactions(req));
    }

    @Operation(summary = "点赞或取消点赞社交动态")
    @PostMapping("/account/social_feed/like")
    public ResponseEntity<Map<String, Object>> socialFeedLike(
            @RequestBody(required = false) SocialFeedActionRequest req) {
        return ResponseEntity.ok(accountSocialFeedService.socialFeedLike(req));
    }

    @Operation(summary = "删除社交动态")
    @PostMapping("/account/social_feed/delete")
    public ResponseEntity<Map<String, Object>> deleteSocialFeed(
            @RequestBody(required = false) SocialFeedActionRequest req) {
        return ResponseEntity.ok(accountSocialFeedService.deleteSocialFeed(req));
    }
}
