package com.laserver.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.laserver.api.pojo.UserCurrency;

public interface UserCurrencyService extends IService<UserCurrency> {

    /**
     * 确保指定用户的货币行存在，不存在时按默认配置初始化。
     */
    UserCurrency ensureUserCurrency(String userId);
}
