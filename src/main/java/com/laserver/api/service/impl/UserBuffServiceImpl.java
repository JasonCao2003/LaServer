package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.UserBuffMapper;
import com.laserver.api.pojo.UserBuff;
import com.laserver.api.service.UserBuffService;
import org.springframework.stereotype.Service;

@Service
public class UserBuffServiceImpl extends ServiceImpl<UserBuffMapper, UserBuff>
        implements UserBuffService {
}
