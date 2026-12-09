package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountClientConfigOperations {

    /**
     * {@code POST /account/get_motd}
     */
    ResponseEntity<JsonNode> getMotd(LegacyApiRequest request);

    /**
     * {@code POST /account/device_capabilities/lookup}
     */
    ResponseEntity<JsonNode> lookupDeviceCapabilities(LegacyApiRequest request);

    /**
     * {@code POST /account/get_latest_build_version}
     */
    ResponseEntity<JsonNode> getLatestBuildVersion(LegacyApiRequest request);

    /**
     * {@code POST /account/get_vars}
     */
    ResponseEntity<JsonNode> getVars(LegacyApiRequest request);

    /**
     * {@code POST /account/support/has_reply}
     */
    ResponseEntity<JsonNode> supportHasReply(LegacyApiRequest request);

    /**
     * {@code POST /account/get_questionnaires}
     */
    ResponseEntity<JsonNode> getQuestionnaires(LegacyApiRequest request);

    /**
     * {@code POST /account/get_surveys}
     */
    ResponseEntity<JsonNode> getSurveys(LegacyApiRequest request);

    /**
     * {@code POST /account/star/get}
     */
    ResponseEntity<JsonNode> getStarTags(LegacyApiRequest request);

    /**
     * {@code POST /account/get_event_schedule}
     */
    ResponseEntity<JsonNode> getEventSchedule(LegacyApiRequest request);

    /**
     * {@code POST /account/get_questionnaire_groups}
     */
    ResponseEntity<JsonNode> getQuestionnaireGroups(LegacyApiRequest request);

    /**
     * {@code POST /account/get_map_defs}
     */
    ResponseEntity<JsonNode> getMapDefs(LegacyApiRequest request);

    /**
     * {@code POST /account/get_video_defs}
     */
    ResponseEntity<JsonNode> getVideoDefs(LegacyApiRequest request);

    /**
     * {@code POST /account/get_radiance_spawn_defs}
     */
    ResponseEntity<JsonNode> getRadianceSpawnDefs(LegacyApiRequest request);

    /**
     * {@code POST /account/remote_config/upload}
     */
    ResponseEntity<JsonNode> uploadRemoteConfig(LegacyApiRequest request);

    /**
     * {@code POST /account/translate}
     */
    ResponseEntity<JsonNode> translate(LegacyApiRequest request);
}
