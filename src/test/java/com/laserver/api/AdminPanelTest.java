package com.laserver.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "server.address=127.0.0.1", "server.ssl.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:panel;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"
})
@AutoConfigureMockMvc
class AdminPanelTest {
    @LocalServerPort int port;
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @Test void restrictsPanelAndProtectsWrites() throws Exception {
        mvc.perform(get("/admin").with(r -> { r.setRemoteAddr("8.8.8.8"); return r; })).andExpect(status().isForbidden());
        mvc.perform(get("/admin").with(r -> { r.setRemoteAddr("192.168.1.2"); return r; })
                .header("X-Forwarded-For","192.168.1.2")).andExpect(status().isForbidden());
        mvc.perform(get("/admin").with(r -> {
            r.setRemoteAddr("192.168.1.2");
            r.setServerName("external.example");
            return r;
        })).andExpect(status().isForbidden());
        mvc.perform(get("/admin").with(r -> {
            r.setRemoteAddr("192.168.1.2");
            r.setServerName("192.168.1.99");
            return r;
        })).andExpect(status().isOk());
        mvc.perform(post("/admin/accounts/sample").param("action","unban")).andExpect(status().isForbidden());
        mvc.perform(get("/admin/requests")).andExpect(status().isOk());
    }

    @Test void monitorRetainsTenCompletedRequestsAndSkipsItself() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        String base = "http://127.0.0.1:" + port;
        for (int i = 0; i < 11; i++) {
            client.send(HttpRequest.newBuilder(URI.create(base + "/ugc/panel-request-" + i)).build(),
                    HttpResponse.BodyHandlers.discarding());
        }
        HttpRequest monitor = HttpRequest.newBuilder(URI.create(base + "/admin/requests")).build();
        for (int i = 0; i < 2; i++) {
            String html = client.send(monitor, HttpResponse.BodyHandlers.ofString()).body();
            assertFalse(html.contains("/ugc/panel-request-0<"));
            for (int n = 1; n <= 10; n++) assertTrue(html.contains("/ugc/panel-request-" + n + "<"));
        }
    }

    @Test void bothPlayersCanReadAnEstablishedFriendship() throws Exception {
        db.update("insert into `user` (id,session) values ('friend-a','sa'),('friend-b','sb')");
        for (String[] pair : new String[][]{{"friend-a","sa","friend-b"},{"friend-b","sb","friend-a"}}) {
            String players = pair[0].equals("friend-a") ? ",\"players\":[\"friend-b\"]" : "";
            mvc.perform(post("/account/get_friends").contentType("application/json")
                    .content("{\"user\":\"" + pair[0] + "\",\"session\":\"" + pair[1] + "\"" + players + "}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.set_friends[0].friend_id").value(pair[2]))
                    .andExpect(jsonPath("$.set_friend_count").value(1));
        }
    }

    @Test void panelUnlocksChatOnBothSides() throws Exception {
        db.update("insert into `user` (id) values ('tree-a'),('tree-b')");
        db.update("insert into friendship(user_id,friend_id) values ('tree-a','tree-b'),('tree-b','tree-a')");
        MockHttpSession session = new MockHttpSession();
        mvc.perform(get("/admin/accounts/tree-a").session(session)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("tree-b")));
        mvc.perform(post("/admin/accounts/tree-a").session(session).param("action","friendTree")
                .param("friend","tree-b").param("token",(String) session.getAttribute("panelToken")))
                .andExpect(status().is3xxRedirection());
        var rows = db.queryForList("select abilities from friend_status where user_id in ('tree-a','tree-b')",String.class);
        assertEquals(2, rows.size());
        for (String abilities : rows) assertTrue(java.util.Arrays.asList(abilities.substring(1,abilities.length()-1).split(",")).contains("6"));
    }

    @Test void collectingAnActionPersistsAndUpgradesIt() throws Exception {
        db.update("insert into `user` (id,session) values ('collector','collect-session')");
        for (int level = 1; level <= 2; level++) {
            mvc.perform(post("/account/collect_collectible").contentType("application/json")
                    .content("{\"user\":\"collector\",\"session\":\"collect-session\",\"name\":\"test-emote\"}"))
                    .andExpect(status().isOk());
            assertEquals(level, db.queryForObject("select level from collectible where user_id='collector' and id='test-emote'",Integer.class));
        }
    }

    @Test void rendersAccountAndAppliesScriptOperations() throws Exception {
        db.update("insert into `user` (id, device_name) values ('sample','测试手机')");
        MockHttpSession session = new MockHttpSession();
        mvc.perform(get("/admin").session(session)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("测试手机")));
        String token = (String) session.getAttribute("panelToken");
        assertNotNull(token);
        for (String action : new String[]{"currency","ban","unban","items","progress","items","progress"}) {
            mvc.perform(post("/admin/accounts/sample").session(session).param("token", token)
                    .param("action", action).param("currency","heart").param("value","12").param("days","2"))
                    .andExpect(status().is3xxRedirection());
        }
        mvc.perform(get("/admin/accounts/sample")).andExpect(status().isOk());
        assertEquals(12, db.queryForObject("select heart from user_currency where user_id='sample'", Integer.class));
        assertEquals("resolved", db.queryForObject("select status from infraction where user_id='sample'", String.class));
        for (String table : new String[]{"unlock_item","status_unlock"})
            assertTrue(db.queryForObject("select count(*) from "+table+" where user_id='sample'", Integer.class)>0);
    }
}
