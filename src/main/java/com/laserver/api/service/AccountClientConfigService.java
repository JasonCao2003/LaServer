package com.laserver.api.service;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.config.DeviceCapabilitiesLookupRequest;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

public interface AccountClientConfigService {

    Map<String, Object> getMotd();

    Map<String, Object> lookupDeviceCapabilities(DeviceCapabilitiesLookupRequest req);

    Map<String, Object> getLatestBuildVersion(HttpServletRequest request);

    Map<String, Object> getVars();

    Map<String, Object> supportHasReply(UserSessionRequest req, HttpServletRequest request);

    Map<String, Object> getQuestionnaires(UserSessionRequest req);

    Map<String, Object> getSurveys(UserSessionRequest req);

    Map<String, Object> getStarTags(UserSessionRequest req);

    Map<String, Object> getEventSchedule(HttpServletRequest request);

    Map<String, Object> getQuestionnaireGroups();

    String getMapDefs();

    Map<String, Object> getVideoDefs(UserSessionRequest req);

    String getRadianceSpawnDefs();

    Map<String, Object> uploadRemoteConfig(UserSessionRequest req);

    Map<String, Object> translate();
}
