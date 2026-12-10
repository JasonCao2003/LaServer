package com.laserver.api.service.impl;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.config.LaServerProperties;
import com.laserver.api.mapper.UserCurrencyMapper;
import com.laserver.api.pojo.UserCurrency;
import com.laserver.api.service.UserCurrencyService;
import com.laserver.api.util.ConfigFileReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserCurrencyServiceImpl extends ServiceImpl<UserCurrencyMapper, UserCurrency>
        implements UserCurrencyService {

    private final LaServerProperties properties;
    private final ConfigFileReader configFileReader;

    @Override
    public UserCurrency ensureUserCurrency(String userId) {
        UserCurrency existing = lambdaQuery()
                .eq(UserCurrency::getUserId, userId)
                .one();
        if (existing != null) {
            return existing;
        }

        LaServerProperties.DefaultCurrency defaults = properties.getDefaultCurrency();
        UserCurrency currency = new UserCurrency();
        currency.setUserId(userId);
        currency.setCandles(defaults.getCandles());
        currency.setHeart(defaults.getHeart());
        currency.setHeartWax(defaults.getHeartWax());
        currency.setPrestige(defaults.getPrestige());
        currency.setPrestigeVip(defaults.getPrestigeVip());
        currency.setPrestigeWax(defaults.getPrestigeWax());
        currency.setSeasonCandle(defaults.getSeasonCandle());
        currency.setSeasonWax(defaults.getSeasonWax());
        currency.setSeasonWax14(defaults.getSeasonWax14());
        currency.setSeasonHeart(defaults.getSeasonHeart());
        currency.setSeasonPassToken(defaults.getSeasonPassToken());
        currency.setVip(defaults.getVip());
        currency.setWax(defaults.getWax());
        currency.setUpdatedAt(LocalDateTime.now());
        save(currency);
        return currency;
    }

    @Override
    public Map<String, Object> buildCurrencyMap(UserCurrency uc) {
        Map<String, Object> cur = new LinkedHashMap<>();
        cur.put("candles", val(uc != null ? uc.getCandles() : null));
        cur.put("heart", val(uc != null ? uc.getHeart() : null));
        cur.put("heart_wax", val(uc != null ? uc.getHeartWax() : null));
        cur.put("prestige", val(uc != null ? uc.getPrestige() : null));
        cur.put("prestige_vip", val(uc != null ? uc.getPrestigeVip() : null));
        cur.put("prestige_wax", val(uc != null ? uc.getPrestigeWax() : null));
        long seasonCandle = val(uc != null ? uc.getSeasonCandle() : null);
        cur.put("season_candle", seasonCandle);
        cur.put("season_wax", val(uc != null ? uc.getSeasonWax() : null));
        cur.put("season_wax_14", val(uc != null ? uc.getSeasonWax14() : null));
        long seasonHeart = val(uc != null ? uc.getSeasonHeart() : null);
        cur.put("season_heart", seasonHeart);
        cur.put("season_pass_token", val(uc != null ? uc.getSeasonPassToken() : null));
        cur.put("vip", val(uc != null ? uc.getVip() : null));
        cur.put("wax", val(uc != null ? uc.getWax() : null));

        int currentSeason = resolveCurrentSeason();
        if (currentSeason > 0) {
            cur.put("season_candle_" + currentSeason, seasonCandle);
            cur.put("season_heart_" + currentSeason, seasonHeart);
        }
        return cur;
    }

    private long val(Long v) {
        return v != null ? v : 0L;
    }

    private int resolveCurrentSeason() {
        JSONObject gc = configFileReader.readJsonObject("game_control.json");
        if (gc != null && gc.getJSONObject("season") != null) {
            return gc.getJSONObject("season").getInt("current_season", 0);
        }
        return 0;
    }
}
