package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountQuestService {

    /**
     * {@code POST /account/get_daily_quests}
     */
    ResponseEntity<JsonNode> getDailyQuests(ApiRequest request);

    /**
     * {@code POST /account/get_weekly_quests}
     */
    ResponseEntity<JsonNode> getWeeklyQuests(ApiRequest request);

    /**
     * {@code POST /account/get_season_quests_v2}
     */
    ResponseEntity<JsonNode> getSeasonQuestsV2(ApiRequest request);

    /**
     * {@code POST /account/get_season_pass_defs}
     */
    ResponseEntity<JsonNode> getSeasonPassDefs(ApiRequest request);

    /**
     * {@code POST /account/quest/get_quest_defs}
     */
    ResponseEntity<JsonNode> getQuestDefs(ApiRequest request);

    /**
     * {@code POST /account/season_finalize}
     */
    ResponseEntity<JsonNode> seasonFinalize(ApiRequest request);

    /**
     * {@code POST /account/season_start}
     */
    ResponseEntity<JsonNode> seasonStart(ApiRequest request);

    /**
     * {@code POST /account/activate_season_quest}
     */
    ResponseEntity<JsonNode> activateSeasonQuest(ApiRequest request);

    /**
     * {@code POST /account/claim_season_quest_reward}
     */
    ResponseEntity<JsonNode> claimSeasonQuestReward(ApiRequest request);

    /**
     * {@code POST /account/get_season_quests}
     */
    ResponseEntity<JsonNode> getSeasonQuests(ApiRequest request);

    /**
     * {@code POST /account/get_account_world_quests}
     */
    ResponseEntity<JsonNode> getAccountWorldQuests(ApiRequest request);

    /**
     * {@code POST /account/claim_quest_reward}
     */
    ResponseEntity<JsonNode> claimQuestReward(ApiRequest request);
}
