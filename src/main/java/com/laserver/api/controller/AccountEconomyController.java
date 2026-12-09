package com.laserver.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface AccountEconomyController {

    @PostMapping("/account/get_currency")
    ResponseEntity<JsonNode> getCurrency(HttpServletRequest request);

    @PostMapping("/account/get_event_currency_defs")
    ResponseEntity<JsonNode> getEventCurrencyDefs(HttpServletRequest request);

    @PostMapping("/account/get_forge_rates")
    ResponseEntity<JsonNode> getForgeRates(HttpServletRequest request);

    @PostMapping("/account/redeem_reward")
    ResponseEntity<JsonNode> redeemReward(HttpServletRequest request);

    @PostMapping("/account/get_currency_defs")
    ResponseEntity<JsonNode> getCurrencyDefs(HttpServletRequest request);

    @PostMapping("/account/get_event_currency")
    ResponseEntity<JsonNode> getEventCurrency(HttpServletRequest request);

    @PostMapping("/account/ack_forge_rate_reset")
    ResponseEntity<JsonNode> ackForgeRateReset(HttpServletRequest request);

    @PostMapping("/account/buy_candle_wax")
    ResponseEntity<JsonNode> buyCandleWax(HttpServletRequest request);
}
