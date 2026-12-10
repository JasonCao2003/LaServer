package com.laserver.api.service;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.economy.BuyCandleWaxRequest;
import com.laserver.api.dto.economy.RedeemRewardRequest;

import java.util.Map;

public interface AccountEconomyService {

    /**
     * {@code POST /account/get_currency}
     */
    Map<String, Object> getCurrency(UserSessionRequest req);

    /**
     * {@code POST /account/get_event_currency_defs}
     */
    Map<String, Object> getEventCurrencyDefs(UserSessionRequest req);

    /**
     * {@code POST /account/get_forge_rates}
     */
    Map<String, Object> getForgeRates(UserSessionRequest req);

    /**
     * {@code POST /account/redeem_reward}
     */
    Map<String, Object> redeemReward(RedeemRewardRequest req);

    /**
     * {@code POST /account/get_currency_defs}
     */
    Map<String, Object> getCurrencyDefs();

    /**
     * {@code POST /account/get_event_currency}
     */
    Map<String, Object> getEventCurrency();

    /**
     * {@code POST /account/ack_forge_rate_reset}
     */
    Map<String, Object> ackForgeRateReset();

    /**
     * {@code POST /account/buy_candle_wax}
     */
    Map<String, Object> buyCandleWax(BuyCandleWaxRequest req);
}
