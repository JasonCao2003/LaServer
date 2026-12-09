package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface QuestController {

    @PostMapping("/service/quest/api/v1/check_for_previous_completion")
    ResponseEntity<JsonNode> checkForPreviousCompletion(HttpServletRequest request);

    @PostMapping("/service/quest/api/v1/get_player_quests")
    ResponseEntity<JsonNode> getPlayerQuests(HttpServletRequest request);

    @PostMapping("/service/quest/api/v1/get_player_quests_by_name")
    ResponseEntity<JsonNode> getPlayerQuestsByName(HttpServletRequest request);

    @PostMapping("/service/quest/api/v1/get_quest_schedule")
    ResponseEntity<JsonNode> getQuestSchedule(HttpServletRequest request);

    @PostMapping("/service/quest/api/v1/create")
    ResponseEntity<JsonNode> questCreate(HttpServletRequest request);

    @PostMapping("/service/quest/api/v1/update_quest")
    ResponseEntity<JsonNode> questUpdate(HttpServletRequest request);
}
