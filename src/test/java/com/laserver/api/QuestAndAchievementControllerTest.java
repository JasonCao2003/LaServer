package com.laserver.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.laserver.api.controller.AccountAchievementController;
import com.laserver.api.controller.AccountQuestController;
import com.laserver.api.controller.QuestController;
import com.laserver.api.dto.achievement.SetAchievementStatsRequest;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.service.AccountAchievementService;
import com.laserver.api.service.AccountQuestService;
import com.laserver.api.service.AchievementDefService;
import com.laserver.api.service.AchievementService;
import com.laserver.api.service.AchievementStatService;
import com.laserver.api.service.PlayerQuestService;
import com.laserver.api.service.QuestService;
import com.laserver.api.service.QuestStatService;
import com.laserver.api.service.UserService;
import com.laserver.api.service.impl.AccountAchievementServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class QuestAndAchievementControllerTest {

    @Mock
    private AccountQuestService accountQuestService;
    @Mock
    private QuestService questService;
    @Mock
    private AccountAchievementService accountAchievementService;
    @Mock
    private UserService userService;
    @Mock
    private AchievementService achievementService;
    @Mock
    private AchievementDefService achievementDefService;
    @Mock
    private AchievementStatService achievementStatService;
    @Mock
    private PlayerQuestService playerQuestService;
    @Mock
    private QuestStatService questStatService;

    private MockMvc mockMvcFor(Object controller) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
        return MockMvcBuilders.standaloneSetup(controller)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(mapper))
                .build();
    }

    @Test
    void accountQuestLegacyStubsReturnExpectedShape() throws Exception {
        when(accountQuestService.getDailyQuests()).thenReturn(Map.of("daily_quests", List.of()));
        when(accountQuestService.getWeeklyQuests()).thenReturn(Map.of("weekly_quests", List.of()));
        when(accountQuestService.getSeasonQuestsV2())
                .thenReturn(Map.of("season_quests", List.of(), "has_season_quests_rewards", List.of()));

        MockMvc mvc = mockMvcFor(new AccountQuestController(accountQuestService));
        mvc.perform(post("/account/get_daily_quests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.daily_quests").isArray());
        mvc.perform(post("/account/get_weekly_quests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weekly_quests").isArray());
        mvc.perform(post("/account/get_season_quests_v2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.season_quests").isArray());
    }

    @Test
    void questControllerRoutesRespondOk() throws Exception {
        when(questService.getPlayerQuests(any())).thenReturn(Map.of("quests", List.of()));
        when(questService.getQuestSchedule()).thenReturn(Map.of("quests", List.of(), "result", "ok"));

        MockMvc mvc = mockMvcFor(new QuestController(questService));
        mvc.perform(post("/service/quest/api/v1/get_player_quests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"user\":\"u1\",\"session\":\"s1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quests").isArray());

        mvc.perform(post("/service/quest/api/v1/get_quest_schedule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"user\":\"u1\",\"session\":\"s1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("ok"));
    }

    @Test
    void accountAchievementControllerAndServiceWork() throws Exception {
        AccountAchievementServiceImpl impl = new AccountAchievementServiceImpl(
                userService, achievementService, achievementDefService,
                achievementStatService, playerQuestService, questStatService
        );

        UserSessionRequest req = new UserSessionRequest();
        req.setUser("u1");
        Map<String, Object> tracking = impl.getAchievementStatsTracking(req);
        List<?> stats = (List<?>) tracking.get("achievement_stats");
        assertEquals(1, stats.size());

        SetAchievementStatsRequest invalid = new SetAchievementStatsRequest();
        assertThrows(com.laserver.api.exception.ApiException.class, () -> impl.setAchievementStats(invalid));

        when(accountAchievementService.getAchievementStatsTracking(any())).thenReturn(tracking);
        MockMvc mvc = mockMvcFor(new AccountAchievementController(accountAchievementService));
        mvc.perform(post("/account/get_achievement_stats_tracking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"user\":\"u1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.achievement_stats[0].type").value("visit_night_vase_count"));
    }
}
