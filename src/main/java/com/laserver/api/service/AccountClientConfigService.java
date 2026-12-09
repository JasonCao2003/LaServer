package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountClientConfigService {

    /**
     * {@code POST /account/get_motd}
     */
    ResponseEntity<JsonNode> getMotd(ApiRequest request);

    /**
     * {@code POST /account/device_capabilities/lookup}
     */
    ResponseEntity<JsonNode> lookupDeviceCapabilities(ApiRequest request);

    /**
     * {@code POST /account/get_latest_build_version}
     */
    ResponseEntity<JsonNode> getLatestBuildVersion(ApiRequest request);

    /**
     * {@code POST /account/get_vars}
     */
    ResponseEntity<JsonNode> getVars(ApiRequest request);

    /**
     * {@code POST /account/support/has_reply}
     */
    ResponseEntity<JsonNode> supportHasReply(ApiRequest request);

    /**
     * {@code POST /account/get_questionnaires}
     */
    ResponseEntity<JsonNode> getQuestionnaires(ApiRequest request);

    /**
     * {@code POST /account/get_surveys}
     */
    ResponseEntity<JsonNode> getSurveys(ApiRequest request);

    /**
     * {@code POST /account/star/get}
     */
    ResponseEntity<JsonNode> getStarTags(ApiRequest request);

    /**
     * {@code POST /account/get_event_schedule}
     */
    ResponseEntity<JsonNode> getEventSchedule(ApiRequest request);

    /**
     * {@code POST /account/get_questionnaire_groups}
     */
    ResponseEntity<JsonNode> getQuestionnaireGroups(ApiRequest request);

    /**
     * {@code POST /account/get_map_defs}
     */
    ResponseEntity<JsonNode> getMapDefs(ApiRequest request);

    /**
     * {@code POST /account/get_video_defs}
     */
    ResponseEntity<JsonNode> getVideoDefs(ApiRequest request);

    /**
     * {@code POST /account/get_radiance_spawn_defs}
     */
    ResponseEntity<JsonNode> getRadianceSpawnDefs(ApiRequest request);

    /**
     * {@code POST /account/remote_config/upload}
     */
    ResponseEntity<JsonNode> uploadRemoteConfig(ApiRequest request);

    /**
     * {@code POST /account/translate}
     */
    ResponseEntity<JsonNode> translate(ApiRequest request);
}
