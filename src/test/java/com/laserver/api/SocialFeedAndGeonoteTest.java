package com.laserver.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.laserver.api.config.LaServerProperties;
import com.laserver.api.controller.AccountGeonoteController;
import com.laserver.api.controller.AccountSocialFeedController;
import com.laserver.api.controller.SocialFeedController;
import com.laserver.api.service.AccountGeonoteService;
import com.laserver.api.service.AccountSocialFeedService;
import com.laserver.api.service.SocialFeedService;
import com.laserver.api.util.GeonoteStore;
import com.laserver.api.util.SocialFeedExtraStore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class SocialFeedAndGeonoteTest {

    @TempDir
    Path tempDir;

    @Mock
    private AccountSocialFeedService accountSocialFeedService;
    @Mock
    private SocialFeedService socialFeedService;
    @Mock
    private AccountGeonoteService accountGeonoteService;

    private LaServerProperties propsWithTempConfigDir() {
        LaServerProperties props = new LaServerProperties();
        props.setConfigDir(tempDir.resolve("config").toString());
        return props;
    }

    private MockMvc mockMvcFor(Object controller) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
        return MockMvcBuilders.standaloneSetup(controller)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(mapper))
                .build();
    }

    @Test
    void extraStoreSaveLoadAndResourceLookup() {
        SocialFeedExtraStore store = new SocialFeedExtraStore(propsWithTempConfigDir());
        store.saveExtra("feed-uuid-1:abcd1234",
                Map.of("pos", "(1,2,3)", "resource_id", "rec-xyz-999"),
                false, List.of("music"), true);

        Map<String, Object> extra = store.feedExtra("feed-uuid-1");
        assertEquals("(1,2,3)", extra.get("pos"));
        assertEquals("rec-xyz-999", extra.get("resource_id"));
        assertEquals(false, store.commentsEnabled("feed-uuid-1"));
        assertEquals(List.of("music"), store.tags("feed-uuid-1", List.of()));
        assertEquals("feed-uuid-1", store.findFeedIdByResourceId("rec-xyz-999"));
    }

    @Test
    void geonoteStoreLifecycle() {
        GeonoteStore store = new GeonoteStore(propsWithTempConfigDir());
        Map<String, Object> created = store.create("u1", "SkyKid", "Hello Shrine",
                "SeasonMeditationShrineNormal", "CandleSpace", 101, 0L,
                List.of(1.0, 2.0, 3.0), 0L, List.of(), List.of(), false);
        assertNotNull(created);
        String gid = (String) created.get("geonote_id");

        Map<String, Object> mutated = store.mutate(gid, true, true, false, 3, "u2");
        assertNotNull(mutated);
        assertEquals(1, mutated.get("likes"));
        assertEquals(3, mutated.get("emoji_id"));

        Map<String, Object> edited = store.edit(gid, "Updated Note", "u1");
        assertNotNull(edited);
        assertEquals("Updated Note", edited.get("message"));

        Map<String, Object> payload = store.payload("u1", 101, 10, false);
        assertEquals(1, ((List<?>) payload.get("geonotes")).size());

        store.delete(gid, "u1", false);
        Map<String, Object> afterDelete = store.payload("u1", 101, 10, false);
        assertEquals(0, ((List<?>) afterDelete.get("geonotes")).size());
    }

    @Test
    void socialFeedAndGeonoteControllersRespondOk() throws Exception {
        when(socialFeedService.socialFeedComments(any())).thenReturn(Map.of("comments", List.of(), "local", List.of()));
        when(accountSocialFeedService.socialFeedLike(any())).thenReturn(Map.of("result", "ok"));
        when(accountGeonoteService.deleteGeonote(any())).thenReturn(Map.of("result", "ok"));

        mockMvcFor(new SocialFeedController(socialFeedService))
                .perform(post("/service/social-feed/api/v2/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comments").isArray());

        mockMvcFor(new AccountSocialFeedController(accountSocialFeedService))
                .perform(post("/account/social_feed/like")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"user\":\"u1\",\"session\":\"s1\",\"social_feed_id\":\"f1\",\"liked\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("ok"));

        mockMvcFor(new AccountGeonoteController(accountGeonoteService))
                .perform(post("/account/geonote/delete_geonote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"user\":\"u1\",\"session\":\"s1\",\"geonote_id\":\"g1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("ok"));
    }
}
