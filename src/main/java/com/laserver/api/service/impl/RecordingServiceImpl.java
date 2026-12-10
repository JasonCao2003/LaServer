package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.laserver.api.dto.recording.RecordingCreateRequest;
import com.laserver.api.dto.recording.RecordingGetRequest;
import com.laserver.api.dto.recording.RecordingUpdateRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.service.RecordingService;
import com.laserver.api.util.RecordingStore;
import com.laserver.api.util.SocialFeedExtraStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 留影蜡烛（Recording v1/v2 与 UGC 分块下载）服务实现（对应 LaServer_PY service/recording/*）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecordingServiceImpl implements RecordingService {

    private static final String NIL_ID = "00000000-0000-0000-0000-000000000000";
    private final AtomicLong idCounter = new AtomicLong(0L);

    private final RecordingStore recordingStore;
    private final SocialFeedExtraStore socialFeedExtraStore;

    @Override
    public Map<String, Object> recordingCreate(RecordingCreateRequest req) {
        String author = req != null ? req.resolveAuthor() : "";
        String rid = req != null ? StrUtil.trim(req.getRecordingId()) : "";
        if (StrUtil.isBlank(rid) || StrUtil.isBlank(recordingStore.safeId(rid))) {
            rid = newObjectId(author);
        }
        String levelId = req != null ? StrUtil.nullToEmpty(req.getLevelId()) : "";
        JSONObject recData = parseRecordingData(req != null ? req.getRecordingData() : null);

        JSONObject record = new JSONObject();
        record.set("recording_id", rid);
        record.set("user_id", StrUtil.blankToDefault(author, NIL_ID));
        record.set("level_id", levelId);
        record.set("name", req != null ? req.resolveName() : "");
        record.set("created_at", System.currentTimeMillis() / 1000L);
        record.set("recording_data", recData);
        recordingStore.saveMeta(rid, record);

        return Map.of("status", "OK", "recording_id", rid);
    }

    @Override
    public Map<String, Object> recordingGet(RecordingGetRequest req) {
        String rid = req != null ? req.resolveRecordingId() : "";
        JSONObject rec = StrUtil.isNotBlank(rid) ? recordingStore.loadMeta(rid) : null;

        if (rec == null && StrUtil.isNotBlank(rid)) {
            String resolved = resolveRecordingIdFromFeed(rid);
            if (StrUtil.isNotBlank(resolved)) {
                JSONObject got = recordingStore.loadMeta(resolved);
                if (got != null) {
                    rec = got;
                    rid = resolved;
                }
            }
        }
        if (rec == null && StrUtil.isBlank(rid)) {
            String uid = req != null ? req.resolveUserId() : null;
            String levelId = req != null ? req.getLevelId() : null;
            rec = recordingStore.latestMeta(uid, levelId);
            if (rec != null) {
                rid = rec.getStr("recording_id", rid);
            }
        }

        if (rec == null) {
            return Map.of("status", "NOT_FOUND", "recording_id", StrUtil.nullToEmpty(rid));
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("level_id", StrUtil.blankToDefault(rec.getStr("level_id"), req != null ? StrUtil.nullToEmpty(req.getLevelId()) : ""));
        resp.put("recording_data", rec.get("recording_data") != null ? rec.get("recording_data") : Map.of());
        resp.put("recording_id", StrUtil.blankToDefault(rec.getStr("recording_id"), rid));
        resp.put("status", "OK");
        resp.put("user_id", StrUtil.blankToDefault(rec.getStr("user_id"), req != null ? StrUtil.nullToEmpty(req.resolveUserId()) : ""));
        return resp;
    }

    @Override
    public Map<String, Object> recordingV2Create(RecordingCreateRequest req, String publicBase) {
        String author = req != null ? req.resolveAuthor() : NIL_ID;
        if (StrUtil.isBlank(author)) {
            author = NIL_ID;
        }
        String rid = req != null ? StrUtil.trim(req.getRecordingId()) : "";
        if (StrUtil.isBlank(rid) || StrUtil.isBlank(recordingStore.safeId(rid))) {
            rid = newObjectId(author);
        }
        String levelId = req != null ? StrUtil.nullToEmpty(req.getLevelId()) : "";
        JSONObject recData = parseRecordingData(req != null ? req.getRecordingData() : null);

        JSONObject existing = recordingStore.loadMeta(rid);
        if (existing != null) {
            String owner = existing.getStr("user_id");
            if (StrUtil.isNotBlank(owner) && !owner.equals(author)) {
                throw new ApiException(HttpStatus.CONFLICT, "RECORDING_ID_CONFLICT");
            }
            if (existing.getJSONObject("seek_table") != null && !existing.getJSONObject("seek_table").isEmpty()) {
                return v2OkPayload(rid, existing, publicBase);
            }
        }

        String line = recData.toString();
        long[] range;
        try {
            range = recordingStore.writeFirstChunk(rid, line);
        } catch (Exception ex) {
            log.warn("recording v2 create 写 ndjson 失败({}): {}", rid, ex.getMessage());
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "STORAGE_ERROR");
        }

        Map<String, Object> seekTable = new LinkedHashMap<>();
        seekTable.put("0", Map.of("start", range[0], "end", range[1]));

        long now = System.currentTimeMillis() / 1000L;
        JSONObject record = new JSONObject();
        record.set("recording_id", rid);
        record.set("user_id", author);
        record.set("level_id", levelId);
        record.set("pool_type", req != null ? StrUtil.nullToEmpty(req.getPoolType()) : "");
        record.set("name", req != null ? req.resolveName() : "");
        record.set("created_at", existing != null ? existing.getLong("created_at", now) : now);
        record.set("updated_at", now);
        record.set("recording_data", recData);
        record.set("seek_table", seekTable);
        record.set("chunk_count", 1);
        record.set("last_chet", recData.getLong("chet", 0L));
        record.set("mode", "v2");
        recordingStore.saveMeta(rid, record);

        return v2OkPayload(rid, record, publicBase);
    }

    @Override
    public Map<String, Object> recordingV2Update(RecordingUpdateRequest req, String publicBase) {
        if (req == null || StrUtil.isBlank(req.getRecordingId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "MISSING_RECORDING_ID");
        }
        if (req.getChunk() == null || req.getChunk() < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_CHUNK");
        }
        String rid = req.getRecordingId().trim();
        int chunk = req.getChunk();
        JSONObject meta = recordingStore.loadMeta(rid);
        if (meta == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "RECORDING_NOT_FOUND");
        }

        JSONObject seekTable = chunk == 0
                ? new JSONObject()
                : (meta.getJSONObject("seek_table") != null ? new JSONObject(meta.getJSONObject("seek_table")) : new JSONObject());
        if (chunk != 0 && seekTable.containsKey(String.valueOf(chunk))) {
            return v2OkPayload(rid, meta, publicBase);
        }
        if (chunk != 0 && chunk != seekTable.size()) {
            throw new ApiException(HttpStatus.CONFLICT, "OUT_OF_ORDER_CHUNK");
        }

        JSONObject recData = parseRecordingData(req.getRecordingData());
        String line = recData.toString();
        long[] range;
        try {
            range = chunk == 0 ? recordingStore.writeFirstChunk(rid, line) : recordingStore.appendChunk(rid, line);
        } catch (Exception ex) {
            log.warn("recording v2 update 写 ndjson 失败({}): {}", rid, ex.getMessage());
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "STORAGE_ERROR");
        }

        seekTable.set(String.valueOf(chunk), Map.of("start", range[0], "end", range[1]));
        meta.set("seek_table", seekTable);
        meta.set("chunk_count", seekTable.size());
        meta.set("last_chet", recData.getLong("chet", meta.getLong("last_chet", 0L)));
        meta.set("updated_at", System.currentTimeMillis() / 1000L);
        meta.set("mode", "v2");
        if (chunk == 0) {
            meta.set("recording_data", recData);
        }
        recordingStore.saveMeta(rid, meta);

        return v2OkPayload(rid, meta, publicBase);
    }

    @Override
    public Map<String, Object> recordingV2Get(RecordingGetRequest req, String publicBase) {
        String rid = req != null ? req.resolveRecordingId() : "";
        JSONObject meta = StrUtil.isNotBlank(rid) ? recordingStore.loadMeta(rid) : null;
        if (meta == null && StrUtil.isNotBlank(rid)) {
            String resolved = resolveRecordingIdFromFeed(rid);
            if (StrUtil.isNotBlank(resolved)) {
                JSONObject got = recordingStore.loadMeta(resolved);
                if (got != null) {
                    meta = got;
                    rid = resolved;
                }
            }
        }
        if (meta == null) {
            return Map.of("status", "NOT_FOUND", "recording_id", StrUtil.nullToEmpty(rid));
        }

        Object seekTable = meta.getJSONObject("seek_table");
        if (seekTable == null || ((JSONObject) seekTable).isEmpty()) {
            Map<String, Map<String, Long>> rebuilt = recordingStore.rebuildSeekTable(rid);
            if (!rebuilt.isEmpty()) {
                meta.set("seek_table", rebuilt);
                recordingStore.saveMeta(rid, meta);
                seekTable = rebuilt;
            } else {
                seekTable = Map.of();
            }
        }

        String finalRid = StrUtil.blankToDefault(meta.getStr("recording_id"), rid);
        String owner = StrUtil.blankToDefault(meta.getStr("user_id"), req != null ? StrUtil.nullToEmpty(req.resolveUserId()) : "");
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("MongoID", SecureUtil.sha1(finalRid).substring(0, 24));
        resp.put("status", "OK");
        resp.put("recording_id", finalRid);
        resp.put("seek_table", seekTable);
        resp.put("link", buildLink(publicBase, finalRid, owner));
        resp.put("user_id", owner);
        resp.put("level_id", StrUtil.blankToDefault(meta.getStr("level_id"), req != null ? StrUtil.nullToEmpty(req.getLevelId()) : ""));
        return resp;
    }

    @Override
    public ResponseEntity<byte[]> serveRecordingUgc(String subpath, String rangeHeader) {
        String normalized = StrUtil.nullToEmpty(subpath).replace("\\", "/");
        int slashIdx = normalized.lastIndexOf('/');
        String name = slashIdx >= 0 ? normalized.substring(slashIdx + 1) : normalized;
        String safeName = recordingStore.safeId(name);
        if (StrUtil.isBlank(safeName)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("not found".getBytes(StandardCharsets.UTF_8));
        }

        File file = new File(recordingStore.recDir(), safeName);
        if (!file.isFile()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("not found".getBytes(StandardCharsets.UTF_8));
        }

        byte[] data;
        try {
            data = Files.readAllBytes(file.toPath());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("not found".getBytes(StandardCharsets.UTF_8));
        }

        int total = data.length;
        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept-Ranges", "bytes");
        headers.set("Cache-Control", "no-cache");
        headers.setContentType(new MediaType("text", "plain", StandardCharsets.UTF_8));

        if (StrUtil.isBlank(rangeHeader)) {
            return ResponseEntity.ok().headers(headers).body(data);
        }

        int[] parsed = parseByteRange(rangeHeader, total);
        if (parsed == null) {
            headers.set("Content-Range", "bytes */" + total);
            return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE).headers(headers).body(new byte[0]);
        }

        int start = parsed[0];
        int end = parsed[1];
        headers.set("Content-Range", "bytes " + start + "-" + end + "/" + total);
        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .headers(headers)
                .body(Arrays.copyOfRange(data, start, end + 1));
    }

    private Map<String, Object> v2OkPayload(String rid, JSONObject meta, String publicBase) {
        String finalRid = StrUtil.blankToDefault(meta.getStr("recording_id"), rid);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("status", "OK");
        resp.put("recording_id", finalRid);
        resp.put("link", buildLink(publicBase, finalRid, meta.getStr("user_id")));
        resp.put("seek_table", meta.get("seek_table") != null ? meta.get("seek_table") : Map.of());
        return resp;
    }

    private String buildLink(String publicBase, String rid, String userId) {
        String base = StrUtil.removeSuffix(StrUtil.nullToEmpty(publicBase), "/");
        String uid = StrUtil.blankToDefault(userId, "_");
        return base + "/ugc/" + uid + "/" + recordingStore.safeId(rid) + ".ndjson";
    }

    private String resolveRecordingIdFromFeed(String feedId) {
        for (String candidate : new String[]{feedId.split(":")[0], feedId}) {
            JSONObject rec = socialFeedExtraStore.loadRecord(candidate);
            JSONObject extra = rec != null ? rec.getJSONObject("extra_data") : null;
            String resId = extra != null ? extra.getStr("resource_id") : null;
            if (StrUtil.isNotBlank(resId) && !resId.equals(feedId)) {
                return resId;
            }
        }
        return null;
    }

    private JSONObject parseRecordingData(Object raw) {
        if (raw instanceof Map<?, ?> m) {
            return new JSONObject(m);
        }
        if (raw instanceof String s && StrUtil.isNotBlank(s)) {
            try {
                return JSONUtil.parseObj(s);
            } catch (Exception ignored) {
                return new JSONObject();
            }
        }
        return new JSONObject();
    }

    private String newObjectId(String seed) {
        String raw = StrUtil.nullToEmpty(seed) + "|" + System.currentTimeMillis() + "|" + idCounter.incrementAndGet();
        return SecureUtil.sha1(raw).substring(0, 24);
    }

    private int[] parseByteRange(String header, int total) {
        String h = header.trim();
        if (!h.toLowerCase().startsWith("bytes=")) {
            return null;
        }
        String spec = h.substring(6).split(",")[0].trim();
        int dash = spec.indexOf('-');
        if (dash < 0) {
            return null;
        }
        String a = spec.substring(0, dash).trim();
        String b = spec.substring(dash + 1).trim();
        try {
            int start;
            int end;
            if (a.isEmpty()) {
                int suffixLen = Integer.parseInt(b);
                start = Math.max(0, total - suffixLen);
                end = total - 1;
            } else {
                start = Integer.parseInt(a);
                end = b.isEmpty() ? total - 1 : Integer.parseInt(b);
            }
            if (start < 0 || start > end || start >= total) {
                return null;
            }
            return new int[]{start, Math.min(end, total - 1)};
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
