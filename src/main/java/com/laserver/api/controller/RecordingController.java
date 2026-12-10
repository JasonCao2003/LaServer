package com.laserver.api.controller;

import cn.hutool.core.util.StrUtil;
import com.laserver.api.dto.recording.RecordingCreateRequest;
import com.laserver.api.dto.recording.RecordingGetRequest;
import com.laserver.api.dto.recording.RecordingUpdateRequest;
import com.laserver.api.service.RecordingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "留影录制服务", description = "留影蜡烛 v1/v2 上传、查询与分块下载接口")
@RestController
@RequiredArgsConstructor
public class RecordingController {

    private final RecordingService recordingService;

    @Operation(summary = "创建留影（v1）")
    @PostMapping("/service/recording/api/v1/create")
    public ResponseEntity<Map<String, Object>> recordingCreate(
            @RequestBody(required = false) RecordingCreateRequest req) {
        return ResponseEntity.ok(recordingService.recordingCreate(req));
    }

    @Operation(summary = "获取留影（v1）")
    @PostMapping("/service/recording/api/v1/get")
    public ResponseEntity<Map<String, Object>> recordingGet(
            @RequestBody(required = false) RecordingGetRequest req) {
        return ResponseEntity.ok(recordingService.recordingGet(req));
    }

    @Operation(summary = "创建留影（v2 分块首块）")
    @PostMapping("/service/recording/api/v2/create")
    public ResponseEntity<Map<String, Object>> recordingV2Create(
            @RequestBody(required = false) RecordingCreateRequest req,
            HttpServletRequest request) {
        return ResponseEntity.ok(recordingService.recordingV2Create(req, resolvePublicBase(request)));
    }

    @Operation(summary = "追加留影分块（v2）")
    @PostMapping("/service/recording/api/v2/update")
    public ResponseEntity<Map<String, Object>> recordingV2Update(
            @RequestBody(required = false) RecordingUpdateRequest req,
            HttpServletRequest request) {
        return ResponseEntity.ok(recordingService.recordingV2Update(req, resolvePublicBase(request)));
    }

    @Operation(summary = "获取留影索引与链接（v2）")
    @PostMapping("/service/recording/api/v2/get")
    public ResponseEntity<Map<String, Object>> recordingV2Get(
            @RequestBody(required = false) RecordingGetRequest req,
            HttpServletRequest request) {
        return ResponseEntity.ok(recordingService.recordingV2Get(req, resolvePublicBase(request)));
    }

    @Operation(summary = "下载留影分块文件（支持 Range）")
    @GetMapping("/ugc/{*subpath}")
    public ResponseEntity<byte[]> serveRecordingUgc(
            @PathVariable("subpath") String subpath,
            @RequestHeader(value = "Range", required = false) String rangeHeader) {
        return recordingService.serveRecordingUgc(subpath, rangeHeader);
    }

    private String resolvePublicBase(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        String proto = StrUtil.blankToDefault(request.getHeader("X-Forwarded-Proto"), request.getScheme());
        proto = proto.split(",")[0].trim();
        String host = StrUtil.blankToDefault(request.getHeader("X-Forwarded-Host"), request.getHeader("Host"));
        if (StrUtil.isBlank(host)) {
            host = request.getServerName() + ":" + request.getServerPort();
        }
        return proto + "://" + host;
    }
}
