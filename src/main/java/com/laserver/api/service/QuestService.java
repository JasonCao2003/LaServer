package com.laserver.api.service;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.quest.QuestCreateRequest;
import com.laserver.api.dto.quest.QuestNamesRequest;
import com.laserver.api.dto.quest.QuestUpdateRequest;

import java.util.Map;

public interface QuestService {

    Map<String, Object> checkForPreviousCompletion(QuestNamesRequest req);

    Map<String, Object> getPlayerQuests(UserSessionRequest req);

    Map<String, Object> getPlayerQuestsByName(QuestNamesRequest req);

    Map<String, Object> getQuestSchedule();

    Map<String, Object> questCreate(QuestCreateRequest req);

    Map<String, Object> questUpdate(QuestUpdateRequest req);
}
