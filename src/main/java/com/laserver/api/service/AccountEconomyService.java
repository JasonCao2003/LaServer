package com.laserver.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountEconomyService {

    /**
     * {@code POST /account/get_currency}
     */
    ResponseEntity<JsonNode> getCurrency(ApiRequest request);

    /**
     * {@code POST /account/get_event_currency_defs}
     */
    ResponseEntity<JsonNode> getEventCurrencyDefs(ApiRequest request);

    /**
     * {@code POST /account/get_forge_rates}
     */
    ResponseEntity<JsonNode> getForgeRates(ApiRequest request);

    /**
     * {@code POST /account/redeem_reward}
     */
    ResponseEntity<JsonNode> redeemReward(ApiRequest request);

    /**
     * {@code POST /account/get_currency_defs}
     */
    ResponseEntity<JsonNode> getCurrencyDefs(ApiRequest request);

    /**
     * {@code POST /account/get_event_currency}
     */
    ResponseEntity<JsonNode> getEventCurrency(ApiRequest request);

    /**
     * {@code POST /account/ack_forge_rate_reset}
     */
    ResponseEntity<JsonNode> ackForgeRateReset(ApiRequest request);

    /**
     * {@code POST /account/buy_candle_wax}
     */
    ResponseEntity<JsonNode> buyCandleWax(ApiRequest request);
}
