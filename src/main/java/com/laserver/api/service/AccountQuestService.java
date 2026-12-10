package com.laserver.api.service;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.quest.ClaimWorldQuestRequest;
import com.laserver.api.dto.quest.SeasonQuestActionRequest;

import java.util.Map;

public interface AccountQuestService {

    Map<String, Object> getDailyQuests();

    Map<String, Object> getWeeklyQuests();

    Map<String, Object> getSeasonQuestsV2();

    Map<String, Object> getSeasonPassDefs();

    String getQuestDefs();

    Map<String, Object> seasonFinalize(UserSessionRequest req);

    Map<String, Object> seasonStart(UserSessionRequest req);

    Map<String, Object> activateSeasonQuest(SeasonQuestActionRequest req);

    Map<String, Object> claimSeasonQuestReward(SeasonQuestActionRequest req);

    Map<String, Object> getSeasonQuests(UserSessionRequest req);

    Map<String, Object> getAccountWorldQuests(UserSessionRequest req);

    Map<String, Object> claimQuestReward(ClaimWorldQuestRequest req);
}
