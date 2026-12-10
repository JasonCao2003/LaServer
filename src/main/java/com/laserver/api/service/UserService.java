package com.laserver.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.laserver.api.pojo.User;

public interface UserService extends IService<User> {

    /**
     * 根据 userId 与 session 校验用户会话，无效时返回 null。
     */
    User findByIdAndSession(String userId, String session);
}
