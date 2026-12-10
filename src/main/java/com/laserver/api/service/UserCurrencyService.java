package com.laserver.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.laserver.api.pojo.UserCurrency;

import java.util.Map;

public interface UserCurrencyService extends IService<UserCurrency> {

    /**
     * 确保指定用户的货币行存在，不存在时按默认配置初始化。
     */
    UserCurrency ensureUserCurrency(String userId);

    /**
     * 构建统一的货币快照字典（对应 LaServer_PY currency_helper.build_currency）。
     */
    Map<String, Object> buildCurrencyMap(UserCurrency userCurrency);
}
