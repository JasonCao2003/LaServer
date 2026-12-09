package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface AccountQuestController {

    @PostMapping("/account/get_daily_quests")
    ResponseEntity<JsonNode> getDailyQuests(HttpServletRequest request);

    @PostMapping("/account/get_weekly_quests")
    ResponseEntity<JsonNode> getWeeklyQuests(HttpServletRequest request);

    @PostMapping("/account/get_season_quests_v2")
    ResponseEntity<JsonNode> getSeasonQuestsV2(HttpServletRequest request);

    @PostMapping("/account/get_season_pass_defs")
    ResponseEntity<JsonNode> getSeasonPassDefs(HttpServletRequest request);

    @PostMapping("/account/quest/get_quest_defs")
    ResponseEntity<JsonNode> getQuestDefs(HttpServletRequest request);

    @PostMapping("/account/season_finalize")
    ResponseEntity<JsonNode> seasonFinalize(HttpServletRequest request);

    @PostMapping("/account/season_start")
    ResponseEntity<JsonNode> seasonStart(HttpServletRequest request);

    @PostMapping("/account/activate_season_quest")
    ResponseEntity<JsonNode> activateSeasonQuest(HttpServletRequest request);

    @PostMapping("/account/claim_season_quest_reward")
    ResponseEntity<JsonNode> claimSeasonQuestReward(HttpServletRequest request);

    @PostMapping("/account/get_season_quests")
    ResponseEntity<JsonNode> getSeasonQuests(HttpServletRequest request);

    @PostMapping("/account/get_account_world_quests")
    ResponseEntity<JsonNode> getAccountWorldQuests(HttpServletRequest request);

    @PostMapping("/account/claim_quest_reward")
    ResponseEntity<JsonNode> claimQuestReward(HttpServletRequest request);
}
