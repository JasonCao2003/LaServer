package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.UserPickupMapper;
import com.laserver.api.pojo.UserPickup;
import com.laserver.api.service.UserPickupService;
import org.springframework.stereotype.Service;

@Service
public class UserPickupServiceImpl extends ServiceImpl<UserPickupMapper, UserPickup>
        implements UserPickupService {
}
