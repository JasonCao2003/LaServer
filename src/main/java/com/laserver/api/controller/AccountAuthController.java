package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface AccountAuthController {

    @PostMapping("/account/auth/create")
    ResponseEntity<JsonNode> authCreate(HttpServletRequest request);

    @PostMapping("/account/create")
    ResponseEntity<JsonNode> createAccount(HttpServletRequest request);

    @PostMapping("/account/auth/login")
    ResponseEntity<JsonNode> authLogin(HttpServletRequest request);

    @PostMapping("/account/login")
    ResponseEntity<JsonNode> login(HttpServletRequest request);
}
