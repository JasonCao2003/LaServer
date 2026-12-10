package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.UserMapper;
import com.laserver.api.pojo.User;
import com.laserver.api.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public User findByIdAndSession(String userId, String session) {
        if (StrUtil.isBlank(userId) || StrUtil.isBlank(session)) {
            return null;
        }
        return lambdaQuery()
                .eq(User::getId, userId)
                .eq(User::getSession, session)
                .one();
    }
}
