package com.laserver.api.controller;

import com.laserver.api.dto.common.UserSessionRequest;
import com.laserver.api.dto.economy.BuyCandleWaxRequest;
import com.laserver.api.dto.economy.RedeemRewardRequest;
import com.laserver.api.service.AccountEconomyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "账号经济", description = "货币查询、活动代币、锻造率与蜡烛锻造接口")
@RestController
@RequiredArgsConstructor
public class AccountEconomyController {

    private final AccountEconomyService accountEconomyService;

    @Operation(summary = "获取用户货币余额")
    @PostMapping("/account/get_currency")
    public ResponseEntity<Map<String, Object>> getCurrency(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountEconomyService.getCurrency(req));
    }

    @Operation(summary = "获取活动货币定义")
    @PostMapping("/account/get_event_currency_defs")
    public ResponseEntity<Map<String, Object>> getEventCurrencyDefs(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountEconomyService.getEventCurrencyDefs(req));
    }

    @Operation(summary = "获取玩家锻造档位")
    @PostMapping("/account/get_forge_rates")
    public ResponseEntity<Map<String, Object>> getForgeRates(
            @RequestBody(required = false) UserSessionRequest req) {
        return ResponseEntity.ok(accountEconomyService.getForgeRates(req));
    }

    @Operation(summary = "兑换奖励（新手礼物等）")
    @PostMapping("/account/redeem_reward")
    public ResponseEntity<Map<String, Object>> redeemReward(
            @RequestBody(required = false) RedeemRewardRequest req) {
        return ResponseEntity.ok(accountEconomyService.redeemReward(req));
    }

    @Operation(summary = "获取货币定义（旧版兼容）")
    @PostMapping("/account/get_currency_defs")
    public ResponseEntity<Map<String, Object>> getCurrencyDefs() {
        return ResponseEntity.ok(accountEconomyService.getCurrencyDefs());
    }

    @Operation(summary = "获取活动货币（旧版兼容）")
    @PostMapping("/account/get_event_currency")
    public ResponseEntity<Map<String, Object>> getEventCurrency() {
        return ResponseEntity.ok(accountEconomyService.getEventCurrency());
    }

    @Operation(summary = "确认锻造率重置")
    @PostMapping("/account/ack_forge_rate_reset")
    public ResponseEntity<Map<String, Object>> ackForgeRateReset() {
        return ResponseEntity.ok(accountEconomyService.ackForgeRateReset());
    }

    @Operation(summary = "锻造蜡烛 / 熔炼烛火")
    @PostMapping("/account/buy_candle_wax")
    public ResponseEntity<Map<String, Object>> buyCandleWax(
            @RequestBody(required = false) BuyCandleWaxRequest req) {
        return ResponseEntity.ok(accountEconomyService.buyCandleWax(req));
    }
}
