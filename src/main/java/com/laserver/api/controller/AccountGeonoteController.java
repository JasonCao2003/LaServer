package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface AccountGeonoteController {

    @PostMapping("/account/get_user_geonotes")
    ResponseEntity<JsonNode> getUserGeonotes(HttpServletRequest request);

    @PostMapping("/account/geonote/get_user_geonotes")
    ResponseEntity<JsonNode> getUserGeonotes2(HttpServletRequest request);

    @PostMapping("/account/geonote/request_geonotes_for_n_friends")
    ResponseEntity<JsonNode> requestGeonotesForNFriends(HttpServletRequest request);

    @PostMapping({"/account/geonote/create_geonote2", "/account/create_geonote2"})
    ResponseEntity<JsonNode> createGeonote2(HttpServletRequest request);

    @PostMapping({"/account/geonote/create_bug_report_geonote", "/account/create_bug_report_geonote"})
    ResponseEntity<JsonNode> createBugReportGeonote(HttpServletRequest request);

    @PostMapping({"/account/geonote/social_geonote2", "/account/social_geonote2"})
    ResponseEntity<JsonNode> socialGeonote2(HttpServletRequest request);

    @PostMapping({"/account/geonote/delete_geonote", "/account/delete_geonote"})
    ResponseEntity<JsonNode> deleteGeonote(HttpServletRequest request);

    @PostMapping({"/account/geonote/delete_bug_report_geonote", "/account/delete_bug_report_geonote"})
    ResponseEntity<JsonNode> deleteBugReportGeonote(HttpServletRequest request);

    @PostMapping({"/account/geonote/edit_message_geonote", "/account/edit_message_geonote"})
    ResponseEntity<JsonNode> editMessageGeonote(HttpServletRequest request);

    @PostMapping({"/account/geonote/request_n_bug_report_geonotes", "/account/request_n_bug_report_geonotes"})
    ResponseEntity<JsonNode> requestNBugReportGeonotes(HttpServletRequest request);
}
