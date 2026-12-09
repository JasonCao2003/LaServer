package com.laserver.api.service;

import com.laserver.api.pojo.Message;

public interface MessageService {

    Message getByKey(String id, String userId);

    boolean save(Message row);

    boolean updateByKey(Message row);

    boolean removeByKey(String id, String userId);
}
