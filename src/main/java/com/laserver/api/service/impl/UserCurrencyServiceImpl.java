package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.config.LaServerProperties;
import com.laserver.api.mapper.UserCurrencyMapper;
import com.laserver.api.pojo.UserCurrency;
import com.laserver.api.service.UserCurrencyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserCurrencyServiceImpl extends ServiceImpl<UserCurrencyMapper, UserCurrency>
        implements UserCurrencyService {

    private final LaServerProperties properties;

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
}
