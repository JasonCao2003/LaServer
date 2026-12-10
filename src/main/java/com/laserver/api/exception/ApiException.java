package com.laserver.api.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 业务异常，支持精确指定 HTTP 状态码与兼容 Flask 端的 JSON 响应体。
 */
@Getter
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final Map<String, Object> body;

    public ApiException(HttpStatus status, String error) {
        this(status, error, null, null);
    }

    public ApiException(HttpStatus status, String error, String code) {
        this(status, error, code, null);
    }

    public ApiException(HttpStatus status, String error, String code, Map<String, Object> extra) {
        super(error);
        this.status = status;
        Map<String, Object> payload = new LinkedHashMap<>();
        if (error != null) {
            payload.put("error", error);
        }
        if (code != null) {
            payload.put("code", code);
        }
        if (extra != null) {
            payload.putAll(extra);
        }
        this.body = payload;
    }

    public ApiException(HttpStatus status, Map<String, Object> customBody) {
        super(String.valueOf(customBody.getOrDefault("message", customBody.getOrDefault("error", "API Error"))));
        this.status = status;
        this.body = new LinkedHashMap<>(customBody);
    }
}
