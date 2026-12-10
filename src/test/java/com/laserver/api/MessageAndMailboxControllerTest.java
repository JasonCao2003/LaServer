package com.laserver.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.laserver.api.config.LaServerProperties;
import com.laserver.api.controller.AccountMessageController;
import com.laserver.api.controller.MessageController;
import com.laserver.api.dto.message.MailboxMessageActionRequest;
import com.laserver.api.mapper.MessageMapper;
import com.laserver.api.service.AccountMessageService;
import com.laserver.api.service.UserService;
import com.laserver.api.service.impl.MessageServiceImpl;
import com.laserver.api.util.ConfigFileReader;
import com.laserver.api.util.PendingMessageBroker;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MessageAndMailboxControllerTest {

    @Mock
    private AccountMessageService accountMessageService;
    @Mock
    private MessageMapper messageMapper;
    @Mock
    private UserService userService;

    private MockMvc mockMvcFor(Object controller) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
        return MockMvcBuilders.standaloneSetup(controller)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(mapper))
                .build();
    }

    @Test
    void pendingMessageBrokerEnqueueBroadcastAndDrain() {
        PendingMessageBroker broker = new PendingMessageBroker();
        broker.enqueue("u1", Map.of("msg_id", "m1", "msg", "hello"));
        broker.broadcast(List.of("u1", "u2"), Map.of("msg_id", "m2", "msg", "world"));

        List<Map<String, Object>> u1Msgs = broker.drain("u1", 0L);
        assertEquals(2, u1Msgs.size());
        assertEquals("m1", u1Msgs.get(0).get("msg_id"));
        assertTrue(broker.drain("u1", 0L).isEmpty());

        List<Map<String, Object>> u2Msgs = broker.drain("u2", 0L);
        assertEquals(1, u2Msgs.size());
        assertEquals("m2", u2Msgs.get(0).get("msg_id"));
    }

    @Test
    void messageServiceMarkSeenAndMailboxFallback() throws Exception {
        ConfigFileReader reader = new ConfigFileReader(new LaServerProperties());
        MessageServiceImpl msgService = new MessageServiceImpl(messageMapper, userService, reader);

        MailboxMessageActionRequest seenReq = new MailboxMessageActionRequest();
        seenReq.setMessages(List.of(Map.of("id", "mail-1"), "mail-2"));
        Map<String, Object> seenResp = msgService.markSeen(seenReq);
        assertEquals("OK", seenResp.get("status"));
        assertEquals(2, ((List<?>) seenResp.get("messages")).size());

        MockMvc mvc = mockMvcFor(new MessageController(msgService));
        mvc.perform(post("/service/message/api/v2/get_all")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"user\":\"u1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OK"))
                .andExpect(jsonPath("$.messages").isArray());
    }

    @Test
    void accountMessageControllerRoutesRespondOk() throws Exception {
        when(accountMessageService.sendChatMessage(any()))
                .thenReturn(Map.of("result", "success", "msg_id", "id-1"));
        when(accountMessageService.claimMessageGift(any()))
                .thenReturn(Map.of("result", "ok", "set_app_badge_number", 0));

        MockMvc mvc = mockMvcFor(new AccountMessageController(accountMessageService));
        mvc.perform(post("/account/chat/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"user\":\"u1\",\"session\":\"s1\",\"msg\":\"hi\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("success"));

        mvc.perform(post("/account/claim_message_gifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"user\":\"u1\",\"session\":\"s1\",\"from_id\":\"u2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("ok"));
    }
}
