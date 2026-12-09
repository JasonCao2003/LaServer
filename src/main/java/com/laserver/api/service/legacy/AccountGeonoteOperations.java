package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountGeonoteOperations {

    /**
     * {@code POST /account/get_user_geonotes}
     */
    ResponseEntity<JsonNode> getUserGeonotes(LegacyApiRequest request);

    /**
     * {@code POST /account/geonote/get_user_geonotes}
     */
    ResponseEntity<JsonNode> getUserGeonotes2(LegacyApiRequest request);

    /**
     * {@code POST /account/geonote/request_geonotes_for_n_friends}
     */
    ResponseEntity<JsonNode> requestGeonotesForNFriends(LegacyApiRequest request);

    /**
     * {@code POST /account/geonote/create_geonote2}
     * {@code POST /account/create_geonote2}
     */
    ResponseEntity<JsonNode> createGeonote2(LegacyApiRequest request);

    /**
     * {@code POST /account/geonote/create_bug_report_geonote}
     * {@code POST /account/create_bug_report_geonote}
     */
    ResponseEntity<JsonNode> createBugReportGeonote(LegacyApiRequest request);

    /**
     * {@code POST /account/geonote/social_geonote2}
     * {@code POST /account/social_geonote2}
     */
    ResponseEntity<JsonNode> socialGeonote2(LegacyApiRequest request);

    /**
     * {@code POST /account/geonote/delete_geonote}
     * {@code POST /account/delete_geonote}
     */
    ResponseEntity<JsonNode> deleteGeonote(LegacyApiRequest request);

    /**
     * {@code POST /account/geonote/delete_bug_report_geonote}
     * {@code POST /account/delete_bug_report_geonote}
     */
    ResponseEntity<JsonNode> deleteBugReportGeonote(LegacyApiRequest request);

    /**
     * {@code POST /account/geonote/edit_message_geonote}
     * {@code POST /account/edit_message_geonote}
     */
    ResponseEntity<JsonNode> editMessageGeonote(LegacyApiRequest request);

    /**
     * {@code POST /account/geonote/request_n_bug_report_geonotes}
     * {@code POST /account/request_n_bug_report_geonotes}
     */
    ResponseEntity<JsonNode> requestNBugReportGeonotes(LegacyApiRequest request);
}
