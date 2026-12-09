package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountQuestOperations {

    /**
     * {@code POST /account/get_daily_quests}
     */
    ResponseEntity<JsonNode> getDailyQuests(LegacyApiRequest request);

    /**
     * {@code POST /account/get_weekly_quests}
     */
    ResponseEntity<JsonNode> getWeeklyQuests(LegacyApiRequest request);

    /**
     * {@code POST /account/get_season_quests_v2}
     */
    ResponseEntity<JsonNode> getSeasonQuestsV2(LegacyApiRequest request);

    /**
     * {@code POST /account/get_season_pass_defs}
     */
    ResponseEntity<JsonNode> getSeasonPassDefs(LegacyApiRequest request);

    /**
     * {@code POST /account/quest/get_quest_defs}
     */
    ResponseEntity<JsonNode> getQuestDefs(LegacyApiRequest request);

    /**
     * {@code POST /account/season_finalize}
     */
    ResponseEntity<JsonNode> seasonFinalize(LegacyApiRequest request);

    /**
     * {@code POST /account/season_start}
     */
    ResponseEntity<JsonNode> seasonStart(LegacyApiRequest request);

    /**
     * {@code POST /account/activate_season_quest}
     */
    ResponseEntity<JsonNode> activateSeasonQuest(LegacyApiRequest request);

    /**
     * {@code POST /account/claim_season_quest_reward}
     */
    ResponseEntity<JsonNode> claimSeasonQuestReward(LegacyApiRequest request);

    /**
     * {@code POST /account/get_season_quests}
     */
    ResponseEntity<JsonNode> getSeasonQuests(LegacyApiRequest request);

    /**
     * {@code POST /account/get_account_world_quests}
     */
    ResponseEntity<JsonNode> getAccountWorldQuests(LegacyApiRequest request);

    /**
     * {@code POST /account/claim_quest_reward}
     */
    ResponseEntity<JsonNode> claimQuestReward(LegacyApiRequest request);
}
