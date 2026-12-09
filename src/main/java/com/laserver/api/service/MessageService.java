package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.laserver.api.pojo.Message;
import org.springframework.http.ResponseEntity;

public interface MessageService {

    Message getByKey(String id, String userId);

    boolean save(Message row);

    boolean updateByKey(Message row);

    boolean removeByKey(String id, String userId);

    /**
     * {@code POST /service/message/api/v2/get_all}
     */
    ResponseEntity<JsonNode> getAllMessagesV2(ApiRequest request);

    /**
     * {@code POST /service/message/api/v1/get_all}
     */
    ResponseEntity<JsonNode> getAllMessagesV1(ApiRequest request);

    /**
     * {@code POST /service/message/api/v1/get}
     */
    ResponseEntity<JsonNode> getMessage(ApiRequest request);

    /**
     * {@code POST /service/message/api/v1/mark_received}
     */
    ResponseEntity<JsonNode> markReceived(ApiRequest request);

    /**
     * {@code POST /service/message/api/v1/mark_seen}
     */
    ResponseEntity<JsonNode> markSeen(ApiRequest request);
}
