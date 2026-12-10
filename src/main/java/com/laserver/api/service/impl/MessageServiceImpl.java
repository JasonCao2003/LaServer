package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.laserver.api.dto.message.MailboxListRequest;
import com.laserver.api.dto.message.MailboxMessageActionRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.mapper.MessageMapper;
import com.laserver.api.pojo.Message;
import com.laserver.api.pojo.User;
import com.laserver.api.service.MessageService;
import com.laserver.api.service.UserService;
import com.laserver.api.util.ConfigFileReader;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 邮箱与公告消息服务实现（对应 LaServer_PY service/message/*）。
 */
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private static final String DEFAULT_FROM_ID = "44e9f7e2-c9fb-4328-87d4-3544221856ce";
    private static final Pattern UA_VER_PATTERN = Pattern.compile("Sky-[^/\\s]+/(\\d+(?:\\.\\d+)*)");

    private final MessageMapper messageMapper;
    private final UserService userService;
    private final ConfigFileReader configFileReader;

    @Override
    public Message getByKey(String id, String userId) {
        return messageMapper.selectByKey(id, userId);
    }

    @Override
    public boolean save(Message row) {
        return messageMapper.insert(row) > 0;
    }

    @Override
    public boolean updateByKey(Message row) {
        return messageMapper.updateByKey(row) > 0;
    }

    @Override
    public boolean removeByKey(String id, String userId) {
        return messageMapper.deleteByKey(id, userId) > 0;
    }

    @Override
    public Map<String, Object> getAllMessagesV2(MailboxListRequest req, String userAgent) {
        String uid = req != null ? StrUtil.nullToEmpty(req.resolveUserId()) : "";
        int maxCount = req != null && req.getMaxCount() != null && req.getMaxCount() > 0 ? req.getMaxCount() : 32;
        return buildList(uid, maxCount, userAgent);
    }

    @Override
    public Map<String, Object> getAllMessagesV1(MailboxListRequest req) {
        String uid = req != null ? StrUtil.nullToEmpty(req.resolveUserId()) : "";
        int maxCount = req != null && req.getMaxCount() != null && req.getMaxCount() > 0 ? req.getMaxCount() : 32;
        return buildList(uid, maxCount, null);
    }

    @Override
    public Map<String, Object> getMessage(MailboxMessageActionRequest req, String userAgent) {
        String uid = req != null ? StrUtil.nullToEmpty(req.resolveUserId()) : "";
        List<Object> ids = req != null && req.getMessages() != null ? req.getMessages() : List.of();
        return buildDetail(uid, ids, userAgent);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> markReceived(MailboxMessageActionRequest req) {
        if (req == null || StrUtil.isBlank(req.resolveUserId()) || StrUtil.isBlank(req.getSession())
                || req.getMessages() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid request body");
        }
        User user = userService.findByIdAndSession(req.resolveUserId(), req.getSession());
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session or user not found");
        }

        long now = System.currentTimeMillis() / 1000L;
        List<Map<String, Object>> responseMessages = new ArrayList<>();
        for (Object item : req.getMessages()) {
            String messageId = extractMessageId(item);
            if (StrUtil.isBlank(messageId)) {
                continue;
            }
            Message existing = messageMapper.selectByKey(messageId, user.getId());
            if (existing != null) {
                if (existing.getReceivedAt() == null) {
                    existing.setReceivedAt(now);
                    existing.setUpdatedAt(now);
                    messageMapper.updateByKey(existing);
                }
            } else {
                Message row = new Message();
                row.setId(messageId);
                row.setUserId(user.getId());
                row.setReceivedAt(now);
                row.setCreatedAt(now);
                row.setUpdatedAt(now);
                messageMapper.insert(row);
            }
            responseMessages.add(Map.of(
                    "payload", Map.of(
                            "headers", Map.of("id", messageId, "received_at", now)
                    )
            ));
        }

        return Map.of("status", "OK", "messages", responseMessages);
    }

    @Override
    public Map<String, Object> markSeen(MailboxMessageActionRequest req) {
        List<Object> ids = req != null && req.getMessages() != null ? req.getMessages() : List.of();
        long now = System.currentTimeMillis() / 1000L;
        List<Map<String, Object>> msgs = new ArrayList<>(ids.size());
        for (Object item : ids) {
            String mid = extractMessageId(item);
            if (StrUtil.isNotBlank(mid)) {
                msgs.add(Map.of("payload", Map.of("headers", Map.of("id", mid, "seen_at", now))));
            }
        }
        return Map.of("status", "OK", "messages", msgs);
    }

    private Map<String, Object> buildList(String uid, int maxCount, String userAgent) {
        JSONObject mailbox = loadMailbox();
        String fromId = mailbox.getStr("from_id", DEFAULT_FROM_ID);
        List<JSONObject> mails = filterMails(mailbox.getJSONArray("mails"), userAgent);
        long now = System.currentTimeMillis() / 1000L;

        List<Map<String, Object>> msgs = new ArrayList<>();
        int limit = Math.min(maxCount, mails.size());
        for (int i = 0; i < limit; i++) {
            JSONObject mail = mails.get(i);
            JSONArray att = mail.getJSONArray("attachments");
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("headers", buildHeader(mail, uid, fromId, now));
            payload.put("subject", mail.getStr("subject", ""));
            payload.put("properties", buildProperties(att));
            msgs.add(Map.of("payload", payload));
        }
        return Map.of("status", "OK", "messages", msgs);
    }

    private Map<String, Object> buildDetail(String uid, List<Object> ids, String userAgent) {
        JSONObject mailbox = loadMailbox();
        String fromId = mailbox.getStr("from_id", DEFAULT_FROM_ID);
        List<JSONObject> visible = filterMails(mailbox.getJSONArray("mails"), userAgent);
        Map<String, JSONObject> byId = new LinkedHashMap<>();
        for (JSONObject mail : visible) {
            String id = mail.getStr("id");
            if (StrUtil.isNotBlank(id)) {
                byId.put(id, mail);
            }
        }

        long now = System.currentTimeMillis() / 1000L;
        List<Map<String, Object>> updateMessages = new ArrayList<>();
        for (Object item : ids) {
            String mid = extractMessageId(item);
            JSONObject mail = mid != null ? byId.get(mid) : null;
            if (mail == null) {
                continue;
            }
            JSONArray att = mail.getJSONArray("attachments");
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("headers", buildHeader(mail, uid, fromId, now));
            payload.put("subject", mail.getStr("subject", ""));
            payload.put("body", mail.getStr("body", ""));
            payload.put("properties", buildProperties(att));
            if (att != null && !att.isEmpty()) {
                payload.put("attachments", att);
            }
            updateMessages.add(Map.of("payload", payload));
        }
        return Map.of("status", "OK", "update_messages", updateMessages);
    }

    private JSONObject loadMailbox() {
        JSONObject obj = configFileReader.readJsonObject("mailbox.json");
        if (obj != null) {
            return obj;
        }
        JSONObject fallback = new JSONObject();
        fallback.set("from_id", DEFAULT_FROM_ID);
        fallback.set("mails", new JSONArray());
        return fallback;
    }

    private Map<String, Object> buildHeader(JSONObject mail, String uid, String fromId, long now) {
        long days = mail.getLong("expires_days", 30L);
        JSONArray att = mail.getJSONArray("attachments");
        Map<String, Object> h = new LinkedHashMap<>();
        h.put("id", mail.getStr("id", ""));
        h.put("type", mail.getStr("type", "misc"));
        h.put("from", fromId);
        h.put("to", uid);
        h.put("sent_at", now);
        h.put("received_at", now);
        h.put("expires_at", now + days * 86400L);
        if (att != null && !att.isEmpty()) {
            h.put("has_attachments", true);
        }
        return h;
    }

    private Map<String, Object> buildProperties(JSONArray att) {
        boolean hasCurrencies = false;
        boolean hasUnlocks = false;
        if (att != null) {
            for (int i = 0; i < att.size(); i++) {
                JSONObject a = att.getJSONObject(i);
                if (a != null) {
                    String type = a.getStr("type");
                    if ("currency".equals(type)) {
                        hasCurrencies = true;
                    } else if ("unlock".equals(type)) {
                        hasUnlocks = true;
                    }
                }
            }
        }
        Map<String, Object> props = new LinkedHashMap<>();
        props.put("HasCurrencies", hasCurrencies);
        props.put("HasLinks", false);
        props.put("HasUnlocks", hasUnlocks);
        return props;
    }

    private List<JSONObject> filterMails(JSONArray mails, String ua) {
        List<JSONObject> out = new ArrayList<>();
        if (mails == null) {
            return out;
        }
        int[] ver = parseVersion(ua);
        for (int i = 0; i < mails.size(); i++) {
            JSONObject mail = mails.getJSONObject(i);
            if (mail != null && isVisibleFor(mail, ver)) {
                out.add(mail);
            }
        }
        return out;
    }

    private boolean isVisibleFor(JSONObject mail, int[] ver) {
        String minStr = mail.getStr("min_version");
        String maxStr = mail.getStr("max_version");
        if (ver == null) {
            return StrUtil.isBlank(minStr) && StrUtil.isBlank(maxStr);
        }
        int[] mn = StrUtil.isNotBlank(minStr) ? parseVerTuple(minStr) : null;
        int[] mx = StrUtil.isNotBlank(maxStr) ? parseVerTuple(maxStr) : null;
        if (mn != null && compareVer(ver, mn) < 0) {
            return false;
        }
        return mx == null || compareVer(ver, mx) <= 0;
    }

    private int[] parseVersion(String ua) {
        if (StrUtil.isBlank(ua)) {
            return null;
        }
        Matcher m = UA_VER_PATTERN.matcher(ua);
        if (!m.find()) {
            return null;
        }
        return parseVerTuple(m.group(1));
    }

    private int[] parseVerTuple(String s) {
        String[] parts = s.split("\\.");
        int[] nums = {0, 0, 0};
        for (int i = 0; i < Math.min(3, parts.length); i++) {
            try {
                nums[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException ignored) {
                nums[i] = 0;
            }
        }
        return nums;
    }

    private int compareVer(int[] a, int[] b) {
        for (int i = 0; i < 3; i++) {
            if (a[i] != b[i]) {
                return Integer.compare(a[i], b[i]);
            }
        }
        return 0;
    }

    private String extractMessageId(Object item) {
        if (item instanceof Map<?, ?> m && m.get("id") != null) {
            return String.valueOf(m.get("id"));
        }
        return item != null ? String.valueOf(item) : null;
    }
}
