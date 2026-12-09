package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface QuestOperations {

    /**
     * {@code POST /service/quest/api/v1/check_for_previous_completion}
     */
    ResponseEntity<JsonNode> checkForPreviousCompletion(LegacyApiRequest request);

    /**
     * {@code POST /service/quest/api/v1/get_player_quests}
     */
    ResponseEntity<JsonNode> getPlayerQuests(LegacyApiRequest request);

    /**
     * {@code POST /service/quest/api/v1/get_player_quests_by_name}
     */
    ResponseEntity<JsonNode> getPlayerQuestsByName(LegacyApiRequest request);

    /**
     * {@code POST /service/quest/api/v1/get_quest_schedule}
     */
    ResponseEntity<JsonNode> getQuestSchedule(LegacyApiRequest request);

    /**
     * {@code POST /service/quest/api/v1/create}
     */
    ResponseEntity<JsonNode> questCreate(LegacyApiRequest request);

    /**
     * {@code POST /service/quest/api/v1/update_quest}
     */
    ResponseEntity<JsonNode> questUpdate(LegacyApiRequest request);
}
