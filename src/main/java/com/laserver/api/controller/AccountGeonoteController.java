package com.laserver.api.controller;

import com.laserver.api.dto.geonote.GeonoteActionRequest;
import com.laserver.api.dto.geonote.GeonoteCreateRequest;
import com.laserver.api.dto.geonote.GeonoteQueryRequest;
import com.laserver.api.service.AccountGeonoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "账号留言（Geonote）", description = "神龛/任务点留言与 Bug 反馈留言接口")
@RestController
@RequiredArgsConstructor
public class AccountGeonoteController {

    private final AccountGeonoteService accountGeonoteService;

    @Operation(summary = "获取用户留言")
    @PostMapping({"/account/get_user_geonotes", "/account/geonote/get_user_geonotes"})
    public ResponseEntity<Map<String, Object>> getUserGeonotes(
            @RequestBody(required = false) GeonoteQueryRequest req) {
        return ResponseEntity.ok(accountGeonoteService.getUserGeonotes(req));
    }

    @Operation(summary = "请求 N 位好友的留言")
    @PostMapping("/account/geonote/request_geonotes_for_n_friends")
    public ResponseEntity<Map<String, Object>> requestGeonotesForNFriends(
            @RequestBody(required = false) GeonoteQueryRequest req) {
        return ResponseEntity.ok(accountGeonoteService.requestGeonotesForNFriends(req));
    }

    @Operation(summary = "创建任务/神龛留言")
    @PostMapping({"/account/geonote/create_geonote2", "/account/create_geonote2"})
    public ResponseEntity<Map<String, Object>> createGeonote2(
            @RequestBody(required = false) GeonoteCreateRequest req) {
        return ResponseEntity.ok(accountGeonoteService.createGeonote2(req));
    }

    @Operation(summary = "创建 Bug 反馈留言")
    @PostMapping({"/account/geonote/create_bug_report_geonote", "/account/create_bug_report_geonote"})
    public ResponseEntity<Map<String, Object>> createBugReportGeonote(
            @RequestBody(required = false) GeonoteCreateRequest req) {
        return ResponseEntity.ok(accountGeonoteService.createBugReportGeonote(req));
    }

    @Operation(summary = "留言互动（点赞/隐藏/举报/表情）")
    @PostMapping({"/account/geonote/social_geonote2", "/account/social_geonote2"})
    public ResponseEntity<Map<String, Object>> socialGeonote2(
            @RequestBody(required = false) GeonoteActionRequest req) {
        return ResponseEntity.ok(accountGeonoteService.socialGeonote2(req));
    }

    @Operation(summary = "删除留言")
    @PostMapping({"/account/geonote/delete_geonote", "/account/delete_geonote"})
    public ResponseEntity<Map<String, Object>> deleteGeonote(
            @RequestBody(required = false) GeonoteActionRequest req) {
        return ResponseEntity.ok(accountGeonoteService.deleteGeonote(req));
    }

    @Operation(summary = "删除 Bug 反馈留言")
    @PostMapping({"/account/geonote/delete_bug_report_geonote", "/account/delete_bug_report_geonote"})
    public ResponseEntity<Map<String, Object>> deleteBugReportGeonote(
            @RequestBody(required = false) GeonoteActionRequest req) {
        return ResponseEntity.ok(accountGeonoteService.deleteBugReportGeonote(req));
    }

    @Operation(summary = "编辑留言内容")
    @PostMapping({"/account/geonote/edit_message_geonote", "/account/edit_message_geonote"})
    public ResponseEntity<Map<String, Object>> editMessageGeonote(
            @RequestBody(required = false) GeonoteActionRequest req) {
        return ResponseEntity.ok(accountGeonoteService.editMessageGeonote(req));
    }

    @Operation(summary = "获取 Bug 反馈留言列表")
    @PostMapping({"/account/geonote/request_n_bug_report_geonotes", "/account/request_n_bug_report_geonotes"})
    public ResponseEntity<Map<String, Object>> requestNBugReportGeonotes(
            @RequestBody(required = false) GeonoteQueryRequest req) {
        return ResponseEntity.ok(accountGeonoteService.requestNBugReportGeonotes(req));
    }
}
