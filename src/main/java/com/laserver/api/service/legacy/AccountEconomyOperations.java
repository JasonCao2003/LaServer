package com.laserver.api.service.legacy;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;

public interface AccountEconomyOperations {

    /**
     * {@code POST /account/get_currency}
     */
    ResponseEntity<JsonNode> getCurrency(LegacyApiRequest request);

    /**
     * {@code POST /account/get_event_currency_defs}
     */
    ResponseEntity<JsonNode> getEventCurrencyDefs(LegacyApiRequest request);

    /**
     * {@code POST /account/get_forge_rates}
     */
    ResponseEntity<JsonNode> getForgeRates(LegacyApiRequest request);

    /**
     * {@code POST /account/redeem_reward}
     */
    ResponseEntity<JsonNode> redeemReward(LegacyApiRequest request);

    /**
     * {@code POST /account/get_currency_defs}
     */
    ResponseEntity<JsonNode> getCurrencyDefs(LegacyApiRequest request);

    /**
     * {@code POST /account/get_event_currency}
     */
    ResponseEntity<JsonNode> getEventCurrency(LegacyApiRequest request);

    /**
     * {@code POST /account/ack_forge_rate_reset}
     */
    ResponseEntity<JsonNode> ackForgeRateReset(LegacyApiRequest request);

    /**
     * {@code POST /account/buy_candle_wax}
     */
    ResponseEntity<JsonNode> buyCandleWax(LegacyApiRequest request);
}
