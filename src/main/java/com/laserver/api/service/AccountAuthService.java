package com.laserver.api.service;

import com.laserver.api.dto.auth.AccountCreateRequest;
import com.laserver.api.dto.auth.AccountLoginRequest;
import com.laserver.api.dto.auth.AuthCreateRequest;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

public interface AccountAuthService {

    /**
     * {@code POST /account/auth/create}
     */
    Map<String, Object> authCreate(AuthCreateRequest req, HttpServletRequest request);

    /**
     * {@code POST /account/create}
     */
    Map<String, Object> createAccount(AccountCreateRequest req, HttpServletRequest request);

    /**
     * {@code POST /account/auth/login}
     */
    Map<String, Object> authLogin(AccountLoginRequest req, HttpServletRequest request);

    /**
     * {@code POST /account/login}
     */
    Map<String, Object> login(AccountLoginRequest req, HttpServletRequest request);
}
