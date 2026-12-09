package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.util.MultiValueMap;

import java.net.URI;

/**
 * Request data consumed by the API service methods.
 * The web layer supplies the remote address and preserves the original headers and body.
 */
public interface ApiRequest {

    HttpMethod method();

    URI uri();

    HttpHeaders headers();

    String remoteAddress();

    MultiValueMap<String, String> queryParameters();

    MultiValueMap<String, String> formParameters();

    /** Returns the original body, or an empty array when the request has no body. */
    byte[] rawBody();

    /** Returns the parsed JSON body, or null when the body is absent or invalid JSON. */
    JsonNode jsonBody();
}
