package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.UserConsumableMapper;
import com.laserver.api.pojo.UserConsumable;
import com.laserver.api.service.UserConsumableService;
import org.springframework.stereotype.Service;

@Service
public class UserConsumableServiceImpl extends ServiceImpl<UserConsumableMapper, UserConsumable>
        implements UserConsumableService {
}
