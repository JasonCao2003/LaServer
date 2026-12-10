package com.laserver.api.util;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 内存待发消息队列（对应 LaServer_PY get_pending_messages / websocket_handler.pending_messages），
 * 支持按用户投递、全服广播以及 HTTP 长轮询等待。
 */
@Component
public class PendingMessageBroker {

    private final Map<String, List<Map<String, Object>>> queues = new ConcurrentHashMap<>();
    private final Map<String, Object> monitors = new ConcurrentHashMap<>();

    private Object monitorFor(String userId) {
        return monitors.computeIfAbsent(userId, k -> new Object());
    }

    public void enqueue(String userId, Map<String, Object> message) {
        if (userId == null || userId.isBlank() || message == null) {
            return;
        }
        Object monitor = monitorFor(userId);
        synchronized (monitor) {
            queues.computeIfAbsent(userId, k -> new ArrayList<>()).add(message);
            monitor.notifyAll();
        }
    }

    public void broadcast(Iterable<String> userIds, Map<String, Object> message) {
        if (userIds == null || message == null) {
            return;
        }
        for (String userId : userIds) {
            enqueue(userId, message);
        }
    }

    public List<Map<String, Object>> drain(String userId, long maxWaitMillis) {
        if (userId == null || userId.isBlank()) {
            return List.of();
        }
        Object monitor = monitorFor(userId);
        long deadline = System.currentTimeMillis() + Math.max(0L, maxWaitMillis);
        synchronized (monitor) {
            while (true) {
                List<Map<String, Object>> existing = queues.get(userId);
                if (existing != null && !existing.isEmpty()) {
                    queues.remove(userId);
                    return new ArrayList<>(existing);
                }
                long remaining = deadline - System.currentTimeMillis();
                if (remaining <= 0L) {
                    return List.of();
                }
                try {
                    monitor.wait(Math.min(remaining, 200L));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    return List.of();
                }
            }
        }
    }
}
