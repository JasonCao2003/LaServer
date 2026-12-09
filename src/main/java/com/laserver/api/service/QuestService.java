package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface QuestService {

    /**
     * {@code POST /service/quest/api/v1/check_for_previous_completion}
     */
    ResponseEntity<JsonNode> checkForPreviousCompletion(ApiRequest request);

    /**
     * {@code POST /service/quest/api/v1/get_player_quests}
     */
    ResponseEntity<JsonNode> getPlayerQuests(ApiRequest request);

    /**
     * {@code POST /service/quest/api/v1/get_player_quests_by_name}
     */
    ResponseEntity<JsonNode> getPlayerQuestsByName(ApiRequest request);

    /**
     * {@code POST /service/quest/api/v1/get_quest_schedule}
     */
    ResponseEntity<JsonNode> getQuestSchedule(ApiRequest request);

    /**
     * {@code POST /service/quest/api/v1/create}
     */
    ResponseEntity<JsonNode> questCreate(ApiRequest request);

    /**
     * {@code POST /service/quest/api/v1/update_quest}
     */
    ResponseEntity<JsonNode> questUpdate(ApiRequest request);
}
