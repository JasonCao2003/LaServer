package com.laserver.api.service;

import com.laserver.api.dto.geonote.GeonoteActionRequest;
import com.laserver.api.dto.geonote.GeonoteCreateRequest;
import com.laserver.api.dto.geonote.GeonoteQueryRequest;

import java.util.Map;

public interface AccountGeonoteService {

    /**
     * {@code POST /account/get_user_geonotes}
     * {@code POST /account/geonote/get_user_geonotes}
     */
    Map<String, Object> getUserGeonotes(GeonoteQueryRequest req);

    /**
     * {@code POST /account/geonote/request_geonotes_for_n_friends}
     */
    Map<String, Object> requestGeonotesForNFriends(GeonoteQueryRequest req);

    /**
     * {@code POST /account/geonote/create_geonote2}
     * {@code POST /account/create_geonote2}
     */
    Map<String, Object> createGeonote2(GeonoteCreateRequest req);

    /**
     * {@code POST /account/geonote/create_bug_report_geonote}
     * {@code POST /account/create_bug_report_geonote}
     */
    Map<String, Object> createBugReportGeonote(GeonoteCreateRequest req);

    /**
     * {@code POST /account/geonote/social_geonote2}
     * {@code POST /account/social_geonote2}
     */
    Map<String, Object> socialGeonote2(GeonoteActionRequest req);

    /**
     * {@code POST /account/geonote/delete_geonote}
     * {@code POST /account/delete_geonote}
     */
    Map<String, Object> deleteGeonote(GeonoteActionRequest req);

    /**
     * {@code POST /account/geonote/delete_bug_report_geonote}
     * {@code POST /account/delete_bug_report_geonote}
     */
    Map<String, Object> deleteBugReportGeonote(GeonoteActionRequest req);

    /**
     * {@code POST /account/geonote/edit_message_geonote}
     * {@code POST /account/edit_message_geonote}
     */
    Map<String, Object> editMessageGeonote(GeonoteActionRequest req);

    /**
     * {@code POST /account/geonote/request_n_bug_report_geonotes}
     * {@code POST /account/request_n_bug_report_geonotes}
     */
    Map<String, Object> requestNBugReportGeonotes(GeonoteQueryRequest req);
}
