package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.UserInitializationMapper;
import com.laserver.api.pojo.UserInitialization;
import com.laserver.api.service.UserInitializationService;
import org.springframework.stereotype.Service;

@Service
public class UserInitializationServiceImpl extends ServiceImpl<UserInitializationMapper, UserInitialization>
        implements UserInitializationService {
}
