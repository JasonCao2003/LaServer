package com.laserver.api.service;

import com.laserver.api.dto.message.MailboxListRequest;
import com.laserver.api.dto.message.MailboxMessageActionRequest;
import com.laserver.api.pojo.Message;

import java.util.Map;

public interface MessageService {

    Message getByKey(String id, String userId);

    boolean save(Message row);

    boolean updateByKey(Message row);

    boolean removeByKey(String id, String userId);

    /**
     * {@code POST /service/message/api/v2/get_all}
     */
    Map<String, Object> getAllMessagesV2(MailboxListRequest req, String userAgent);

    /**
     * {@code POST /service/message/api/v1/get_all}
     */
    Map<String, Object> getAllMessagesV1(MailboxListRequest req);

    /**
     * {@code POST /service/message/api/v1/get}
     */
    Map<String, Object> getMessage(MailboxMessageActionRequest req, String userAgent);

    /**
     * {@code POST /service/message/api/v1/mark_received}
     */
    Map<String, Object> markReceived(MailboxMessageActionRequest req);

    /**
     * {@code POST /service/message/api/v1/mark_seen}
     */
    Map<String, Object> markSeen(MailboxMessageActionRequest req);
}
