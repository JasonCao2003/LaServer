package com.laserver.api;

import com.laserver.api.config.LaServerProperties;
import com.laserver.api.controller.AdminFriendController;
import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.starwatch.StarwatchAuthRequest;
import com.laserver.api.pojo.Infraction;
import com.laserver.api.pojo.User;
import com.laserver.api.service.AdminFriendService;
import com.laserver.api.service.UserCurrencyService;
import com.laserver.api.service.UserService;
import com.laserver.api.service.impl.InfractionServiceImpl;
import com.laserver.api.service.impl.StarwatchAuthServiceImpl;
import com.laserver.api.service.impl.TrustServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TrustInfractionStarwatchAdminTest {

    @Mock
    private UserService userService;
    @Mock
    private UserCurrencyService userCurrencyService;
    @Mock
    private AdminFriendService adminFriendService;

    @Test
    void trustServiceAutoCreatesMissingAccountAndReturnsEmptyCapped() {
        LaServerProperties props = new LaServerProperties();
        TrustServiceImpl trustSvc = new TrustServiceImpl(userService, userCurrencyService, props);

        when(userService.getById("new-user-1")).thenReturn(null);
        UserSessionRequest req = new UserSessionRequest();
        req.setUser("new-user-1");

        Map<String, Object> capped = trustSvc.getCapped(req, "127.0.0.1", "Sky-Test/0.26.0");
        assertEquals(List.of(), capped.get("capped"));
        verify(userService).save(any(User.class));
        verify(userCurrencyService).ensureUserCurrency("new-user-1");

        Map<String, Object> trust = trustSvc.getTrust();
        assertEquals(List.of(), trust.get("npcs"));
        assertEquals(List.of(), trust.get("players"));
    }

    @Test
    void infractionServiceRanksHighestSeverity() {
        InfractionServiceImpl infSvc = spy(new InfractionServiceImpl(userService));
        User u = new User();
        u.setId("u1");
        when(userService.findByIdAndSession("u1", "s1")).thenReturn(u);

        Infraction low = new Infraction();
        low.setSeverity("low");
        Infraction high = new Infraction();
        high.setSeverity("high");

        doReturn(new com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper<>(Infraction.class) {
            @Override
            public List<Infraction> list() {
                return List.of(low, high);
            }
        }).when(infSvc).lambdaQuery();

        UserSessionRequest req = new UserSessionRequest();
        req.setUser("u1");
        req.setSession("s1");

        Map<String, Object> res = infSvc.getInfractionsStatusDecorated(req);
        assertEquals("OK", res.get("status"));
        @SuppressWarnings("unchecked")
        Map<String, Object> accessStatus = (Map<String, Object>) res.get("access_status");
        assertNotNull(accessStatus);
        assertEquals("high", accessStatus.get("severity"));
        assertEquals(2, accessStatus.get("infractions_count"));
    }

    @Test
    void starwatchAuthGeneratesJwtAndMqttPayload() {
        StarwatchAuthServiceImpl swSvc = new StarwatchAuthServiceImpl(userService);
        User u = new User();
        u.setId("u1");
        when(userService.lambdaQuery()).thenReturn(new com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper<>(User.class) {
            @Override
            public User one() {
                return u;
            }
        });

        StarwatchAuthRequest req = new StarwatchAuthRequest();
        req.setSessionToken("sess-123");
        req.setDeviceId("dev-456");

        Map<String, Object> resp = swSvc.authenticate(req);
        assertEquals(true, resp.get("isJwt"));
        @SuppressWarnings("unchecked")
        Map<String, Object> mqtt = (Map<String, Object>) resp.get("mqtt");
        String jwt = (String) mqtt.get("password");
        assertNotNull(jwt);
        assertEquals(3, jwt.split("\\.").length);
        assertTrue(String.valueOf(mqtt.get("clientId")).startsWith("sky-beta-game-"));
    }

    @Test
    void adminFriendControllerSupportsGetParams() throws Exception {
        when(adminFriendService.listFriends(any()))
                .thenReturn(Map.of("ok", true, "user", "u1", "count", 0, "friends", List.of()));

        MockMvc mvc = MockMvcBuilders.standaloneSetup(new AdminFriendController(adminFriendService)).build();
        mvc.perform(get("/admin/api/friends_list").param("user", "u1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.user").value("u1"));
    }
}
