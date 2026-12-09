package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

public interface AdminFriendController {

    @RequestMapping(path = "/admin/api/friends_list", method = {RequestMethod.POST, RequestMethod.GET})
    ResponseEntity<JsonNode> listFriends(HttpServletRequest request);

    @RequestMapping(path = "/admin/api/friends_set", method = {RequestMethod.POST, RequestMethod.GET})
    ResponseEntity<JsonNode> setFriends(HttpServletRequest request);

    @RequestMapping(path = "/admin/api/friends_clear", method = {RequestMethod.POST, RequestMethod.GET})
    ResponseEntity<JsonNode> clearFriends(HttpServletRequest request);
}
